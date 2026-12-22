package com.meiocode.hihousing.ai.planning;

import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.planning.dto.ExecutionPlan;
import com.meiocode.hihousing.ai.planning.dto.RequirementTask;
import com.meiocode.hihousing.ai.planning.dto.ServiceGroup;
import org.springframework.stereotype.Component;

@Component
public class PlanValidator {

    public void validate(ExecutionPlan plan) {

        if (plan == null) {
            throw new IllegalArgumentException(
                    "Execution plan cannot be null."
            );
        }

        // Clarification plans do not need execution validation.
        if (plan.requiresClarification()) {
            return;
        }

        if (plan.groups() == null || plan.groups().isEmpty()) {
            throw new IllegalArgumentException(
                    "Execution plan must contain at least one service group."
            );
        }

        for (ServiceGroup group : plan.groups()) {
            validateGroup(group);
        }
    }

    private void validateGroup(ServiceGroup group) {

        if (group == null) {
            throw new IllegalArgumentException(
                    "Service group cannot be null."
            );
        }

        if (group.serviceType() == null) {
            throw new IllegalArgumentException(
                    "Service type cannot be null."
            );
        }

        if (group.serviceType() == RequestMode.CONVERSATION) {
            throw new IllegalArgumentException(
                    "Conversation cannot be used as an execution service."
            );
        }

        if (group.tasks() == null || group.tasks().isEmpty()) {
            throw new IllegalArgumentException(
                    "Service group must contain at least one task."
            );
        }

        for (RequirementTask task : group.tasks()) {
            validateTask(group, task);
        }
    }

    private void validateTask(
            ServiceGroup group,
            RequirementTask task
    ) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null."
            );
        }

        if (task.taskId() == null || task.taskId().isBlank()) {
            throw new IllegalArgumentException(
                    "Task ID cannot be empty."
            );
        }

        if (task.serviceType() != group.serviceType()) {
            throw new IllegalArgumentException(
                    "Task service type does not match its service group."
            );
        }

        if (task.capability() == null || task.capability().isBlank()) {
            throw new IllegalArgumentException(
                    "Task capability cannot be empty."
            );
        }

        if (task.parameters() == null) {
            throw new IllegalArgumentException(
                    "Task parameters cannot be null."
            );
        }

        validateCapability(task);
    }

    private void validateCapability(RequirementTask task) {

        switch (task.serviceType()) {

            case DATA_QUERY -> validateDataQueryCapability(task);

            case SEMANTIC_SEARCH -> validateSemanticSearchCapability(task);

            default -> throw new IllegalArgumentException(
                    "Unsupported service type: " + task.serviceType()
            );
        }
    }

    private void validateDataQueryCapability(RequirementTask task) {

        switch (task.capability()) {

            case "HOUSING_PRICE_TREND" -> {
                if (!task.parameters().containsKey("district")
                        || task.parameters().get("district") == null
                        || task.parameters().get("district").toString().isBlank()) {

                    throw new IllegalArgumentException(
                            "HOUSING_PRICE_TREND requires district."
                    );
                }
            }

            default -> throw new IllegalArgumentException(
                    "Unsupported Data Query capability: " + task.capability()
            );
        }
    }

    private void validateSemanticSearchCapability(RequirementTask task) {

        switch (task.capability()) {

            case "COMMUNITY_SEMANTIC_SEARCH" -> {
                if (task.query() == null || task.query().isBlank()) {
                    throw new IllegalArgumentException(
                            "COMMUNITY_SEMANTIC_SEARCH requires a query."
                    );
                }
            }

            default -> throw new IllegalArgumentException(
                    "Unsupported Semantic Search capability: " + task.capability()
            );
        }
    }
}