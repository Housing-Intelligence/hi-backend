package com.meiocode.hihousing.ai.analyzer;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface RequestAnalyzer {

    @SystemMessage(fromResource = "docs/system-prompt/request-analyzer.txt")
    @UserMessage("""
            Business Context:
            {{context}}

            Recent Conversation History:
            {{history}}

            Current User Message:
            {{userMessage}}
            """)
    RequestAnalysis analyze(
            @V("context") String context,
            @V("history") String history,
            @V("userMessage") String userMessage
    );
}
