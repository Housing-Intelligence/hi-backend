package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.analyzer.RequestAnalyzerService;
import com.meiocode.hihousing.ai.dto.ChatRequest;
import com.meiocode.hihousing.ai.dto.ChatResponse;
import com.meiocode.hihousing.ai.dto.IntentResult;
import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.memory.ConversationHistoryBuilder;
import com.meiocode.hihousing.ai.memory.ContextBuilder;
import com.meiocode.hihousing.ai.memory.MemoryManager;
import com.meiocode.hihousing.ai.router.IntentRouter;

import com.meiocode.hihousing.conversation.repository.ConversationRepository;
import com.meiocode.hihousing.message.dto.CreateMessageRequest;
import com.meiocode.hihousing.message.dto.MessageResponse;
import com.meiocode.hihousing.message.entity.Message;
import com.meiocode.hihousing.message.repository.MessageRepository;
import com.meiocode.hihousing.message.service.MessageService;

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

        private final MemoryManager memoryManager;
        private final ContextBuilder contextBuilder;
        private final ConversationHistoryBuilder historyBuilder;

        private final RequestAnalyzerService requestAnalyzerService;
        private final StateUpdateCoordinator stateUpdateCoordinator;

        private final IntentRouter intentRouter;
        private final AnswerGenerator answerGenerator;

        public ChatServiceImpl(
                        ConversationRepository conversationRepository,
                        MessageRepository messageRepository,
                        MessageService messageService,
                        ChatMemoryProvider chatMemoryProvider,
                        ChatMemoryStore chatMemoryStore,
                        MemoryManager memoryManager,
                        ContextBuilder contextBuilder,
                        ConversationHistoryBuilder historyBuilder,
                        RequestAnalyzerService requestAnalyzerService,
                        StateUpdateCoordinator stateUpdateCoordinator,
                        IntentRouter intentRouter,
                        AnswerGenerator answerGenerator) {
                this.conversationRepository = conversationRepository;
                this.messageRepository = messageRepository;
                this.messageService = messageService;
                this.chatMemoryProvider = chatMemoryProvider;
                this.chatMemoryStore = chatMemoryStore;
                this.memoryManager = memoryManager;
                this.contextBuilder = contextBuilder;
                this.historyBuilder = historyBuilder;
                this.requestAnalyzerService = requestAnalyzerService;
                this.stateUpdateCoordinator = stateUpdateCoordinator;
                this.intentRouter = intentRouter;
                this.answerGenerator = answerGenerator;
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
                String userMessageText = request.content().trim();

                // 2. Get conversation memory
                ChatMemory memory = chatMemoryProvider.get(memoryId);

                // 3. Restore recent history from PostgreSQL if Redis is empty
                if (memory.messages().isEmpty()) {
                        restoreMemoryFromDatabase(conversationId, memory);
                }

                // 4. Build history snapshot BEFORE adding current message
                String history = historyBuilder.build(
                                List.copyOf(memory.messages()));

                // 5. Load business context
                String context = loadContext(userId, conversationId);

                // 6. Persist current USER message
                MessageResponse userMessage = messageService.create(
                                conversationId,
                                userId,
                                new CreateMessageRequest(userMessageText));

                try {
                        // 7. Add current USER message to ChatMemory
                        memory.add(UserMessage.from(userMessageText));

                        // 8. Analyze current request using context and history
                        RequestAnalysis analysis = requestAnalyzerService.analyze(
                                        context,
                                        history,
                                        userMessageText);

                        log.info("Request analysis: {}", analysis);

                        // 9. Update conversation state if needed
                        stateUpdateCoordinator.updateIfNeeded(
                                        conversationId,
                                        analysis);

                        // Refresh context after state updates
                        context = loadContext(userId, conversationId);

                        // 10. Handle clarification
                        if (analysis.requiresClarification()) {

                                String answer = answerGenerator.generate(
                                                context,
                                                history,
                                                userMessageText,
                                                List.of(),
                                                analysis.missingInformation());

                                return saveAndReturn(
                                                conversationId,
                                                userId,
                                                userMessage,
                                                memory,
                                                answer);
                        }

                        // 11. Execute identified intents
                        List<IntentResult> results = intentRouter.route(
                                        analysis);

                        // 12. Generate final answer
                        String answer = answerGenerator.generate(
                                        context,
                                        history,
                                        userMessageText,
                                        results,
                                        List.of());

                        // 13. Persist final answer and update ChatMemory
                        return saveAndReturn(
                                        conversationId,
                                        userId,
                                        userMessage,
                                        memory,
                                        answer);

                } catch (RuntimeException exception) {

                        invalidateMemory(memoryId, exception);
                        throw exception;
                }
        }

        private String loadContext(
                        Long userId,
                        Long conversationId) {

                var aiContext = memoryManager.loadContext(
                                userId,
                                conversationId);

                return contextBuilder.build(aiContext);
        }

        private ChatResponse saveAndReturn(
                        Long conversationId,
                        Long userId,
                        MessageResponse userMessage,
                        ChatMemory memory,
                        String answer) {

                MessageResponse assistantMessage = messageService.saveAssistantMessage(
                                conversationId,
                                userId,
                                answer);

                // Add only the final answer to ChatMemory
                memory.add(AiMessage.from(answer));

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
                                                .findTop10ByConversationIdOrderByCreatedAtDescIdDesc(
                                                                conversationId));

                // Database query is newest-first.
                // ChatMemory requires chronological order.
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
