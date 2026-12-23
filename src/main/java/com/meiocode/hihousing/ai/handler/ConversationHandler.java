package com.meiocode.hihousing.ai.handler;

import com.meiocode.hihousing.ai.dto.IntentInstruction;
import com.meiocode.hihousing.ai.dto.IntentResult;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.router.RequestHandler;
import com.meiocode.hihousing.ai.service.ConversationAi;

import org.springframework.stereotype.Component;

@Component
public class ConversationHandler implements RequestHandler {

    private final ConversationAi conversationAi;

    public ConversationHandler(ConversationAi conversationAi) {
        this.conversationAi = conversationAi;
    }

    @Override
    public RequestMode getSupportedIntent() {
        return RequestMode.CONVERSATION;
    }

    @Override
    public IntentResult handle(
            String memoryId,
            String context,
            String userMessage,
            IntentInstruction instruction) {

        String conversationInput = """
                Original user message:
                %s

                Conversation task:
                %s
                """.formatted(
                userMessage,
                instruction.instruction());

        String content = conversationAi.chat(
                context,
                conversationInput);

        return new IntentResult(
                RequestMode.CONVERSATION,
                content);
    }
}
