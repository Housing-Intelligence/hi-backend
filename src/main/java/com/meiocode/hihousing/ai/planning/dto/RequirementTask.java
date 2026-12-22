package com.meiocode.hihousing.ai.planning.dto;

import com.meiocode.hihousing.ai.enums.RequestMode;

import java.util.Map;

/**
 * An executable task created from a requirement.
 */
public record RequirementTask(

        String taskId,

        RequestMode serviceType,

        String capability,

        String description,

        String query,

        Map<String, Object> parameters

) {}