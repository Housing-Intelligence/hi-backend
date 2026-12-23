package com.meiocode.hihousing.ai.service;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface AiChat {

    @SystemMessage(fromResource = "docs/system-prompt/ai-chat.txt")
    String chat(
            @MemoryId String memoryId,
            @V("context") String context,
            @UserMessage String prompt
    );
}
