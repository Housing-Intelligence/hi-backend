package com.meiocode.hihousing.ai.router;

import com.meiocode.hihousing.ai.dto.IntentInstruction;
import com.meiocode.hihousing.ai.dto.IntentResult;
import com.meiocode.hihousing.ai.enums.RequestMode;

public interface RequestHandler {

    RequestMode getSupportedIntent();

    IntentResult handle(
            String memoryId,
            String context,
            String userMessage,
            IntentInstruction instruction
    );
}
