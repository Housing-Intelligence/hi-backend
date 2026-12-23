package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.dto.IntentResult;

import java.util.List;

public interface AnswerGenerator {

    String generate(
            String context,
            String history,
            String userMessage,
            List<IntentResult> results,
            List<String> missingInformation
    );
}
