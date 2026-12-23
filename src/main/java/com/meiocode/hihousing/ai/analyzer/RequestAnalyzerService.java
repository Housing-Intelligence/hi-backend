package com.meiocode.hihousing.ai.analyzer;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;

public interface RequestAnalyzerService {

    RequestAnalysis analyze(
            String context,
            String history,
            String userMessage
    );
}
