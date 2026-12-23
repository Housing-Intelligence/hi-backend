package com.meiocode.hihousing.ai.analyzer;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface RequestAnalyzer {

    @SystemMessage(fromResource = "docs/system-prompt/request-analyzer.txt")
    RequestAnalysis analyze(
            @V("context") String context,
            @UserMessage String message
    );
}