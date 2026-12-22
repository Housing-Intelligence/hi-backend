package com.meiocode.hihousing.ai.planning.dto;

import java.util.List;

/**
 * Complete execution plan for a user request.
 */
public record ExecutionPlan(

        List<ServiceGroup> groups,

        boolean requiresClarification,

        List<String> missingInformation

) {}