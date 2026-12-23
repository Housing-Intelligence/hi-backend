package com.meiocode.hihousing.ai.planning.dto;

import java.util.List;

public record AggregatedResult(
        boolean success,
        List<TaskResult> results,
        List<String> errors
) {}
