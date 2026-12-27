package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.analyzer.RequestAnalyzerService;
import com.meiocode.hihousing.ai.client.ConversationServiceClient;
import com.meiocode.hihousing.ai.dto.*;
import com.meiocode.hihousing.ai.memory.*;
import com.meiocode.hihousing.ai.router.IntentRouter;
import com.meiocode.hihousing.message.dto.MessageResponse;
import com.meiocode.hihousing.message.entity.MessageRole;
import dev.langchain4j.data.message.*;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class ChatServiceImpl implements ChatService {
    private static final Logger log = LoggerFactory.getLogger(ChatServiceImpl.class);
    private final ConversationServiceClient conversationClient;
    private final ChatMemoryProvider memoryProvider;
    private final ChatMemoryStore memoryStore;
    private final MemoryManager memoryManager;
    private final ContextBuilder contextBuilder;
    private final ConversationHistoryBuilder historyBuilder;
    private final RequestAnalyzerService analyzer;
    private final StateUpdateCoordinator stateCoordinator;
    private final IntentRouter router;
    private final AnswerGenerator answerGenerator;

    public ChatServiceImpl(ConversationServiceClient c, ChatMemoryProvider mp, ChatMemoryStore ms, MemoryManager mm,
            ContextBuilder cb, ConversationHistoryBuilder hb, RequestAnalyzerService a, StateUpdateCoordinator sc,
            IntentRouter r, AnswerGenerator ag) {
        conversationClient = c;
        memoryProvider = mp;
        memoryStore = ms;
        memoryManager = mm;
        contextBuilder = cb;
        historyBuilder = hb;
        analyzer = a;
        stateCoordinator = sc;
        router = r;
        answerGenerator = ag;
    }

    public ChatResponse chat(Long conversationId, Long userId, ChatRequest request, String token) {
        conversationClient.getConversation(conversationId, token);
        String memoryId = conversationId.toString();
        String text = request.content().trim();
        ChatMemory memory = memoryProvider.get(memoryId);
        if (memory.messages().isEmpty())
            restoreMemoryFromService(conversationId, memory, token);
        String history = historyBuilder.build(List.copyOf(memory.messages()));
        String context = loadContext(userId, conversationId, token);
        MessageResponse userMessage = conversationClient.createUserMessage(conversationId, text, token);
        try {
            memory.add(UserMessage.from(text));
            RequestAnalysis analysis = analyzer.analyze(context, history, text);
            log.info("Request analysis: {}", analysis);
            stateCoordinator.updateIfNeeded(conversationId, analysis, token);
            context = loadContext(userId, conversationId, token);
            if (analysis.requiresClarification()) {
                String answer = answerGenerator.generate(context, history, text, List.of(),
                        analysis.missingInformation());
                return saveAndReturn(conversationId, userMessage, memory, answer, token);
            }
            List<IntentResult> results = router.route(analysis);
            String answer = answerGenerator.generate(context, history, text, results, List.of());
            return saveAndReturn(conversationId, userMessage, memory, answer, token);
        } catch (RuntimeException ex) {
            try {
                memoryStore.deleteMessages(memoryId);
            } catch (RuntimeException cleanup) {
                ex.addSuppressed(cleanup);
            }
            throw ex;
        }
    }

    private String loadContext(Long userId, Long conversationId, String token) {
        return contextBuilder.build(memoryManager.loadContext(userId, conversationId, token));
    }

    private ChatResponse saveAndReturn(Long id, MessageResponse user, ChatMemory memory, String answer, String token) {
        MessageResponse assistant = conversationClient.saveAssistantMessage(id, answer, token);
        memory.add(AiMessage.from(answer));
        return new ChatResponse(id, user, assistant);
    }

    private void restoreMemoryFromService(Long id, ChatMemory memory, String token) {
        List<MessageResponse> history = new ArrayList<>(conversationClient.getMessages(id, token));
        int from = Math.max(0, history.size() - 10);
        for (MessageResponse m : history.subList(from, history.size())) {
            if (m.role() == MessageRole.USER)
                memory.add(UserMessage.from(m.content()));
            else if (m.role() == MessageRole.ASSISTANT)
                memory.add(AiMessage.from(m.content()));
        }
    }
}
