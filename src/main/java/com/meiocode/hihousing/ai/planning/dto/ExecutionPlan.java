package com.meiocode.hihousing.ai.planning.dto;

import java.util.List;

public record ExecutionPlan(
        List<RequirementTask> tasks,
        boolean requiresClarification,
        List<String> missingInformation
) {}