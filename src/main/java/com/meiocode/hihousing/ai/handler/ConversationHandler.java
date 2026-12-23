
package com.meiocode.hihousing.ai.handler;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.service.AiChat;
import org.springframework.stereotype.Service;

@Service
public class ConversationHandler implements RequestHandler {

    private final AiChat aiChat;

    public ConversationHandler(AiChat aiChat) {
        this.aiChat = aiChat;
    }

    @Override
    public RequestMode getSupportedMode() {
        return RequestMode.CONVERSATION;
    }

    @Override
    public String handle(
            String memoryId,
            String context,
            String message,
            RequestAnalysis analysis) {

        return aiChat.chat(
                memoryId,
                context,
                message
        );
    }
}
