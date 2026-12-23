package com.meiocode.hihousing.ai.planning;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.dto.RequirementAnalysis;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.planning.dto.ExecutionPlan;
import com.meiocode.hihousing.ai.planning.dto.RequirementTask;
import com.meiocode.hihousing.ai.planning.dto.ServiceGroup;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class RequirementPlanner {

    public ExecutionPlan plan(RequestAnalysis analysis) {

        // 1. Handle clarification requests.
        if (analysis.requiresClarification()) {
            return new ExecutionPlan(
                    List.of(),
                    true,
                    analysis.missingInformation());
        }

        // 2. General conversation does not require execution tasks.
        if (analysis.requestMode() == RequestMode.CONVERSATION) {
            return new ExecutionPlan(
                    List.of(),
                    false,
                    List.of());
        }

        // 3. Group requirements by service type.
        Map<RequestMode, List<RequirementTask>> groupedTasks = new EnumMap<>(RequestMode.class);

        if (analysis.requirements() == null
                || analysis.requirements().isEmpty()) {

            throw new IllegalArgumentException(
                    "Request analysis must contain at least one requirement.");
        }

        int taskCounter = 1;

        for (RequirementAnalysis requirement : analysis.requirements()) {

            RequirementTask task = new RequirementTask(
                    "task-" + taskCounter++,
                    requirement.serviceType(),
                    requirement.capability(),
                    requirement.description(),
                    requirement.query(),
                    requirement.parameters());

            groupedTasks
                    .computeIfAbsent(
                            requirement.serviceType(),
                            key -> new ArrayList<>())
                    .add(task);
        }

        // 4. Convert grouped tasks into ServiceGroups.
        List<ServiceGroup> groups = new ArrayList<>();

        for (Map.Entry<RequestMode, List<RequirementTask>> entry : groupedTasks.entrySet()) {

            groups.add(
                    new ServiceGroup(
                            "group-" + entry.getKey().name().toLowerCase(),
                            entry.getKey(),
                            entry.getValue()));
        }

        // 5. Return the complete execution plan.
        return new ExecutionPlan(
                groups,
                false,
                List.of());
    }
}