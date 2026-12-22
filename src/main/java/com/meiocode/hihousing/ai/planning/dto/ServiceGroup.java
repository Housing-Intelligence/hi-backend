package com.meiocode.hihousing.ai.planning.dto;

import com.meiocode.hihousing.ai.enums.RequestMode;

import java.util.List;

/**
 * Groups tasks by the service responsible for execution.
 */
public record ServiceGroup(

        String groupId,

        RequestMode serviceType,

        List<RequirementTask> tasks

) {}