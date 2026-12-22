package com.meiocode.hihousing.ai.handler;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.enums.RequestMode;

public interface RequestHandler {

    /**
     * Returns the request mode supported by this handler.
     */
    RequestMode getSupportedMode();

    /**
     * Handles the analyzed user request.
     */
    String handle(
            String memoryId,
            String context,
            String message,
            RequestAnalysis analysis
    );
}
