package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.analyzer.RequestAnalyzerService;
import com.meiocode.hihousing.ai.dto.AiContext;
import com.meiocode.hihousing.ai.dto.ChatRequest;
import com.meiocode.hihousing.ai.dto.ChatResponse;
import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.memory.ContextBuilder;
import com.meiocode.hihousing.ai.memory.MemoryManager;
import com.meiocode.hihousing.ai.planning.PlanExecutor;
import com.meiocode.hihousing.ai.planning.PlanValidator;
import com.meiocode.hihousing.ai.planning.RequirementPlanner;
import com.meiocode.hihousing.ai.planning.ResultAggregator;
import com.meiocode.hihousing.conversation.repository.ConversationRepository;
import com.meiocode.hihousing.message.dto.CreateMessageRequest;
import com.meiocode.hihousing.message.dto.MessageResponse;
import com.meiocode.hihousing.message.entity.Message;
import com.meiocode.hihousing.message.repository.MessageRepository;
import com.meiocode.hihousing.message.service.MessageService;
import com.meiocode.hihousing.ai.router.IntentRouter;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.planning.dto.AggregatedResult;
import com.meiocode.hihousing.ai.planning.dto.TaskResult;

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
import java.util.Optional;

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
    private final RequestAnalyzerService requestAnalyzerService;
    private final StateUpdateCoordinator stateUpdateCoordinator;
    private final IntentRouter intentRouter;
    private final RequirementPlanner requirementPlanner;
    private final PlanValidator planValidator;
    private final PlanExecutor planExecutor;
    private final ResultAggregator resultAggregator;

    public ChatServiceImpl(
            ConversationRepository conversationRepository,
            MessageRepository messageRepository,
            MessageService messageService,
            ChatMemoryProvider chatMemoryProvider,
            ChatMemoryStore chatMemoryStore,
            MemoryManager memoryManager,
            ContextBuilder contextBuilder,
            RequestAnalyzerService requestAnalyzerService,
            StateUpdateCoordinator stateUpdateCoordinator,
            IntentRouter intentRouter,
            RequirementPlanner requirementPlanner,
            PlanValidator planValidator,
            PlanExecutor planExecutor,
            ResultAggregator resultAggregator) {

        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.messageService = messageService;
        this.chatMemoryProvider = chatMemoryProvider;
        this.chatMemoryStore = chatMemoryStore;
        this.memoryManager = memoryManager;
        this.contextBuilder = contextBuilder;
        this.requestAnalyzerService = requestAnalyzerService;
        this.stateUpdateCoordinator = stateUpdateCoordinator;
        this.intentRouter = intentRouter;
        this.requirementPlanner = requirementPlanner;
        this.planValidator = planValidator;
        this.planExecutor = planExecutor;
        this.resultAggregator = resultAggregator;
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
        String message = request.content().trim();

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
                new CreateMessageRequest(message));

        // 6. Analyze user request and update conversation state
        RequestAnalysis analysis;

        try {
            analysis = requestAnalyzerService.analyze(
                    context,
                    message);

            log.info("Request analysis: {}", analysis);

            Optional<?> stateUpdate = stateUpdateCoordinator.updateIfNeeded(
                    conversationId,
                    analysis);

            // Refresh context when conversation state changes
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

        // 7. Process the request
        String answer;

        try {

            // General conversation and clarification
            // continue using the existing IntentRouter.
            if (analysis.requestMode() == RequestMode.CONVERSATION
                    || analysis.requiresClarification()) {

                answer = intentRouter.route(
                        memoryId,
                        context,
                        message,
                        analysis);

            } else {

                // 7.1 Create execution plan
                var executionPlan = requirementPlanner.plan(analysis);

                // 7.2 Validate execution plan
                planValidator.validate(executionPlan);

                // 7.3 Execute tasks
                List<TaskResult> taskResults = planExecutor.execute(executionPlan);

                // 7.4 Aggregate results
                AggregatedResult aggregatedResult = resultAggregator.aggregate(taskResults);

                // 7.5 Convert aggregated results into a response
                answer = formatAggregatedResult(aggregatedResult);
            }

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

    private String formatAggregatedResult(AggregatedResult result) {

        StringBuilder answer = new StringBuilder();

        if (result.success()) {
            answer.append("All tasks completed successfully.\n");
        } else {
            answer.append("Some tasks could not be completed.\n");
        }

        for (TaskResult taskResult : result.results()) {

            answer.append("\nTask: ")
                    .append(taskResult.taskId());

            if (taskResult.success()) {

                answer.append("\nStatus: SUCCESS")
                        .append("\nResult: ")
                        .append(taskResult.data());

            } else {

                answer.append("\nStatus: FAILED")
                        .append("\nError: ")
                        .append(taskResult.error());
            }
        }

        return answer.toString();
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
