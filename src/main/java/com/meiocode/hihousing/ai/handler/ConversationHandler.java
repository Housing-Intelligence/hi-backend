package com.meiocode.hihousing.ai.handler;

import com.meiocode.hihousing.ai.dto.IntentInstruction;
import com.meiocode.hihousing.ai.dto.IntentResult;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.router.RequestHandler;

import org.springframework.stereotype.Component;

@Component
public class ConversationHandler implements RequestHandler {

    @Override
    public RequestMode getSupportedIntent() {
        return RequestMode.CONVERSATION;
    }

    @Override
    public IntentResult handle(IntentInstruction instruction) {

        return new IntentResult(
                RequestMode.CONVERSATION,
                instruction.instruction()
        );
    }
}
