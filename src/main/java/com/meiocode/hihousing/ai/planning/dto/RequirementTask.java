package com.meiocode.hihousing.ai.planning.dto;

import com.meiocode.hihousing.ai.enums.RequestMode;

import java.util.Map;

public record RequirementTask(
        String taskId,
        RequestMode requestMode,
        String intent,
        String description,
        String query,
        Map<String, Object> parameters
) {}
