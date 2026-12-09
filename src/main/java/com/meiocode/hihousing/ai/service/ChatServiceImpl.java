package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.analyzer.RequestAnalyzerService;
import com.meiocode.hihousing.ai.dto.AiContext;
import com.meiocode.hihousing.ai.dto.ChatRequest;
import com.meiocode.hihousing.ai.dto.ChatResponse;
import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.memory.ContextBuilder;
import com.meiocode.hihousing.ai.memory.MemoryManager;
import com.meiocode.hihousing.conversation.repository.ConversationRepository;
import com.meiocode.hihousing.message.dto.CreateMessageRequest;
import com.meiocode.hihousing.message.dto.MessageResponse;
import com.meiocode.hihousing.message.entity.Message;
import com.meiocode.hihousing.message.repository.MessageRepository;
import com.meiocode.hihousing.message.service.MessageService;
import java.util.Optional;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatServiceImpl.class);

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final MessageService messageService;
    private final ChatMemoryProvider chatMemoryProvider;
    private final ChatMemoryStore chatMemoryStore;
    private final AiChat aiChat;
    private final MemoryManager memoryManager;
    private final ContextBuilder contextBuilder;
    private final RequestAnalyzerService requestAnalyzerService;
    private final StateUpdateCoordinator stateUpdateCoordinator;

    public ChatServiceImpl(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            MessageService messageService,
            ChatMemoryProvider chatMemoryProvider,
            ChatMemoryStore chatMemoryStore,
            AiChat aiChat,
            MemoryManager memoryManager,
            ContextBuilder contextBuilder,
            RequestAnalyzerService requestAnalyzerService,
            StateUpdateCoordinator stateUpdateCoordinator) {

        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.messageService = messageService;
        this.chatMemoryProvider = chatMemoryProvider;
        this.chatMemoryStore = chatMemoryStore;
        this.aiChat = aiChat;
        this.memoryManager = memoryManager;
        this.contextBuilder = contextBuilder;
        this.requestAnalyzerService = requestAnalyzerService;
        this.stateUpdateCoordinator = stateUpdateCoordinator;
    }

    @Override
    public ChatResponse chat(
            Long conversationId,
            Long userId,
            ChatRequest request) {

        // 1. Verify conversation ownership
        if (!conversationRepository
                .existsByIdAndUserId(conversationId, userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Conversation not found: " + conversationId);
        }

        String memoryId = conversationId.toString();

        // 2. Get conversation memory
        ChatMemory memory = chatMemoryProvider.get(memoryId);

        // 3. Restore history from PostgreSQL if Redis is empty
        if (memory.messages().isEmpty()) {
            restoreMemoryFromDatabase(conversationId, memory);
        }

        // 4. Load business context
        AiContext aiContext = memoryManager.loadContext(
                userId,
                conversationId);

        String context = contextBuilder.build(aiContext);

        // 5. Save USER message to PostgreSQL
        MessageResponse userMessage = messageService.create(
                conversationId,
                userId,
                new CreateMessageRequest(request.content()));

        // 6. Analyze user request and update conversation state.
        RequestAnalysis analysis;

        try {
            analysis = requestAnalyzerService.analyze(
                    context,
                    request.content().trim());

            log.info("Request analysis: {}", analysis);

            Optional<?> stateUpdate = stateUpdateCoordinator.updateIfNeeded(
                    conversationId,
                    analysis);

            // Refresh context when conversation state changes.
            if (stateUpdate.isPresent()) {
                AiContext updatedContext = memoryManager.loadContext(
                        userId,
                        conversationId);

                context = contextBuilder.build(updatedContext);
            }

        } catch (RuntimeException exception) {
            invalidateMemory(memoryId, exception);
            throw exception;
        }

        // 7. Generate conversational response.
        String answer;

        try {
            answer = aiChat.chat(
                    memoryId,
                    context,
                    request.content().trim());
        } catch (RuntimeException exception) {
            invalidateMemory(memoryId, exception);
            throw exception;
        }

        // 8. Save ASSISTANT message to PostgreSQL
        MessageResponse assistantMessage;

        try {
            assistantMessage = messageService.saveAssistantMessage(
                    conversationId,
                    userId,
                    answer);
        } catch (RuntimeException exception) {
            invalidateMemory(memoryId, exception);
            throw exception;
        }

        // 9. Return response
        return new ChatResponse(
                conversationId,
                userMessage,
                assistantMessage);
    }

    private void restoreMemoryFromDatabase(
            Long conversationId,
            ChatMemory memory) {

        List<Message> history = new ArrayList<>(
                messageRepository
                        .findTop9ByConversationIdOrderByCreatedAtDescIdDesc(
                                conversationId));

        Collections.reverse(history);

        for (Message message : history) {

            ChatMessage chatMessage = switch (message.getRole()) {
                case USER -> UserMessage.from(message.getContent());
                case ASSISTANT -> AiMessage.from(message.getContent());
            };

            memory.add(chatMessage);
        }
    }

    private void invalidateMemory(
            String memoryId,
            RuntimeException originalException) {

        try {
            chatMemoryStore.deleteMessages(memoryId);
        } catch (RuntimeException cleanupException) {
            originalException.addSuppressed(cleanupException);
        }
    }
}
