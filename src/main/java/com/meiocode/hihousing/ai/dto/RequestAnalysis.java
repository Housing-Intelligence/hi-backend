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

        // Overall business intent.
        String intent,

        // Parameters shared by the overall request.
        Map<String, Object> parameters,

        // Individual requirements identified by the LLM.
        List<RequirementAnalysis> requirements,

        // Information needed for further clarification.
        List<String> missingInformation,

        // Whether clarification is required.
        boolean requiresClarification,

        // Explicit changes to the current housing search state.
        Map<String, Object> stateUpdates

) {}