package com.meiocode.hihousing.ai.planning;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.planning.dto.ExecutionPlan;
import com.meiocode.hihousing.ai.planning.dto.RequirementTask;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RequirementPlanner {

    public ExecutionPlan plan(RequestAnalysis analysis) {

        if (analysis.requiresClarification()) {
            return new ExecutionPlan(
                    List.of(),
                    true,
                    analysis.missingInformation()
            );
        }

        if (analysis.requestMode() == RequestMode.CONVERSATION) {
            return new ExecutionPlan(
                    List.of(),
                    false,
                    List.of()
            );
        }

        RequirementTask task = new RequirementTask(
                "task-1",
                analysis.requestMode(),
                analysis.intent(),
                "Execute " + analysis.intent(),
                analysis.requestMode() == RequestMode.SEMANTIC_SEARCH
                        ? analysis.intent()
                        : null,
                analysis.parameters()
        );

        return new ExecutionPlan(
                List.of(task),
                false,
                List.of()
        );
    }
}
