package com.meiocode.hihousing.ai.dto;

import com.meiocode.hihousing.ai.enums.RequestMode;

import java.util.List;
import java.util.Map;

/**
 * Structured analysis of a user's request.
 */
public record RequestAnalysis(

        // High-level request category.
        RequestMode requestMode,

        // Specific business intent, e.g. LOCATION_RECOMMENDATION.
        String intent,

        // Extracted structured parameters, e.g. location and budget.
        Map<String, Object> parameters,

        // User requirements, e.g. QUIETNESS and GREEN_SPACE.
        List<String> requirements,

        // Information needed for further clarification.
        List<String> missingInformation,

        // Whether clarification is required before proceeding.
        boolean requiresClarification

) {
}