package com.meiocode.hihousing.ai.dto;

import java.util.List;
import java.util.Map;

public record SemanticSearchResponse(
        boolean success,
        List<Map<String, Object>> results,
        String error
) {

    public static SemanticSearchResponse success(
            List<Map<String, Object>> results) {

        return new SemanticSearchResponse(true, results, null);
    }

    public static SemanticSearchResponse failure(String error) {
        return new SemanticSearchResponse(false, null, error);
    }
}
