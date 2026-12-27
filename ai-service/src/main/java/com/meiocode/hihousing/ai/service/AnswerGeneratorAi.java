package com.meiocode.hihousing.ai.service;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface AnswerGeneratorAi {

    @SystemMessage(fromResource = "docs/system-prompt/answer-generator.txt")
    @UserMessage("""
            Business Context:
            {{context}}

            Recent Conversation History:
            {{history}}

            Current User Message:
            {{userMessage}}

            Intent Execution Results:
            {{results}}

            Missing Information:
            {{missingInformation}}
            """)
    String generate(
            @V("context") String context,
            @V("history") String history,
            @V("userMessage") String userMessage,
            @V("results") String results,
            @V("missingInformation") String missingInformation
    );
}
