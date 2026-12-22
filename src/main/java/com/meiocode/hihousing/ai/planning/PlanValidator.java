package com.meiocode.hihousing.ai.planning;

import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.planning.dto.ExecutionPlan;
import com.meiocode.hihousing.ai.planning.dto.RequirementTask;
import org.springframework.stereotype.Component;

@Component
public class PlanValidator {

    public void validate(ExecutionPlan plan) {

        if (plan == null) {
            throw new IllegalArgumentException(
                    "Execution plan cannot be null."
            );
        }

        // A clarification plan does not contain executable tasks.
        if (plan.requiresClarification()) {
            return;
        }

        if (plan.tasks() == null || plan.tasks().isEmpty()) {
            throw new IllegalArgumentException(
                    "Execution plan must contain at least one task."
            );
        }

        for (RequirementTask task : plan.tasks()) {
            validateTask(task);
        }
    }

    private void validateTask(RequirementTask task) {

        if (task == null) {
            throw new IllegalArgumentException(
                    "Task cannot be null."
            );
        }

        if (task.requestMode() == null) {
            throw new IllegalArgumentException(
                    "Task request mode cannot be null."
            );
        }

        if (task.requestMode() == RequestMode.DATA_QUERY) {
            validateDataQueryTask(task);
            return;
        }

        if (task.requestMode() == RequestMode.SEMANTIC_SEARCH) {
            validateSemanticSearchTask(task);
            return;
        }

        throw new IllegalArgumentException(
                "Unsupported task mode: " + task.requestMode()
        );
    }

    private void validateDataQueryTask(RequirementTask task) {

        if (!"HOUSING_PRICE_TREND".equals(task.intent())) {
            throw new IllegalArgumentException(
                    "Unsupported data query intent: " + task.intent()
            );
        }

        if (task.parameters() == null
                || task.parameters().get("district") == null
                || task.parameters().get("district").toString().isBlank()) {

            throw new IllegalArgumentException(
                    "District is required for housing price trend."
            );
        }
    }

    private void validateSemanticSearchTask(RequirementTask task) {

        if (task.intent() == null || task.intent().isBlank()) {
            throw new IllegalArgumentException(
                    "Semantic search intent cannot be empty."
            );
        }

        if (task.parameters() == null) {
            throw new IllegalArgumentException(
                    "Semantic search parameters cannot be null."
            );
        }
    }
}
