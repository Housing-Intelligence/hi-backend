package com.meiocode.hihousing.ai.dto;

import java.util.Map;

public record SemanticSearchRequest(
        String query,
        Map<String, Object> filters
) {}
