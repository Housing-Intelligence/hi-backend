package com.meiocode.hihousing.ai.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface ConversationAi {

    @SystemMessage(fromResource = "docs/system-prompt/ai-chat.txt")
    String chat(
            @V("context") String context,
            @UserMessage String instruction
    );
}
