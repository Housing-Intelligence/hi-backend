package com.meiocode.hihousing.ai.analyzer;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import org.springframework.stereotype.Service;

@Service
public class RequestAnalyzerServiceImpl implements RequestAnalyzerService {

    private final RequestAnalyzer requestAnalyzer;

    public RequestAnalyzerServiceImpl(RequestAnalyzer requestAnalyzer) {
        this.requestAnalyzer = requestAnalyzer;
    }

    @Override
    public RequestAnalysis analyze(String context, String message) {
        return requestAnalyzer.analyze(context, message);
    }
}