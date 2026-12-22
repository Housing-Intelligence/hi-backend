package com.meiocode.hihousing.ai.dto;

import com.meiocode.hihousing.ai.enums.RequestMode;

import java.util.Map;

/**
 * A single requirement identified by the Request Analyzer.
 */
public record RequirementAnalysis(
        String requirementId,

        // Human-readable description of the requirement.
        String description,

        // The service responsible for this requirement.
        RequestMode serviceType,

        // Specific capability required to fulfill this requirement.
        String capability,

        // Natural language query for the service.
        String query,

        // Structured filters and parameters.
        Map<String, Object> parameters
) {}