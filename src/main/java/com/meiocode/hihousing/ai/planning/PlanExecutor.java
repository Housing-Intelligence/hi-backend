package com.meiocode.hihousing.ai.planning;

import com.meiocode.hihousing.ai.client.DataQueryClient;
import com.meiocode.hihousing.ai.client.SemanticSearchClient;
import com.meiocode.hihousing.ai.dto.DataQueryRequest;
import com.meiocode.hihousing.ai.dto.DataQueryResponse;
import com.meiocode.hihousing.ai.dto.SemanticSearchRequest;
import com.meiocode.hihousing.ai.dto.SemanticSearchResponse;
import com.meiocode.hihousing.ai.planning.dto.ExecutionPlan;
import com.meiocode.hihousing.ai.planning.dto.RequirementTask;
import com.meiocode.hihousing.ai.planning.dto.ServiceGroup;
import com.meiocode.hihousing.ai.planning.dto.TaskResult;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PlanExecutor {

    private final DataQueryClient dataQueryClient;
    private final SemanticSearchClient semanticSearchClient;

    public PlanExecutor(
            DataQueryClient dataQueryClient,
            SemanticSearchClient semanticSearchClient
    ) {
        this.dataQueryClient = dataQueryClient;
        this.semanticSearchClient = semanticSearchClient;
    }

    public List<TaskResult> execute(ExecutionPlan plan) {

        List<TaskResult> results = new ArrayList<>();

        if (plan == null || plan.groups() == null) {
            return results;
        }

        // Execute each service group.
        for (ServiceGroup group : plan.groups()) {

            // Execute each task inside the group.
            for (RequirementTask task : group.tasks()) {

                try {
                    TaskResult result = executeTask(task);
                    results.add(result);

                } catch (Exception e) {

                    results.add(
                            TaskResult.failure(
                                    task.taskId(),
                                    e.getMessage()
                            )
                    );
                }
            }
        }

        return results;
    }

    private TaskResult executeTask(RequirementTask task) {

        return switch (task.serviceType()) {

            case DATA_QUERY -> executeDataQuery(task);

            case SEMANTIC_SEARCH -> executeSemanticSearch(task);

            default -> TaskResult.failure(
                    task.taskId(),
                    "Unsupported service type: " + task.serviceType()
            );
        };
    }

    private TaskResult executeDataQuery(RequirementTask task) {

        if (!"HOUSING_PRICE_TREND".equals(task.capability())) {
            return TaskResult.failure(
                    task.taskId(),
                    "Unsupported Data Query capability: " + task.capability()
            );
        }

        DataQueryRequest request = new DataQueryRequest(
                task.capability(),
                task.parameters()
        );

        DataQueryResponse response = dataQueryClient.query(request);

        if (response == null) {
            return TaskResult.failure(
                    task.taskId(),
                    "Data Query returned null response."
            );
        }

        if (!response.success()) {
            return TaskResult.failure(
                    task.taskId(),
                    response.error()
            );
        }

        return TaskResult.success(
                task.taskId(),
                response.data()
        );
    }

    private TaskResult executeSemanticSearch(RequirementTask task) {

        if (!"COMMUNITY_SEMANTIC_SEARCH".equals(task.capability())) {
            return TaskResult.failure(
                    task.taskId(),
                    "Unsupported Semantic Search capability: " + task.capability()
            );
        }

        SemanticSearchRequest request = new SemanticSearchRequest(
                task.query(),
                task.parameters()
        );

        SemanticSearchResponse response =
                semanticSearchClient.search(request);

        if (response == null) {
            return TaskResult.failure(
                    task.taskId(),
                    "Semantic Search returned null response."
            );
        }

        if (!response.success()) {
            return TaskResult.failure(
                    task.taskId(),
                    response.error()
            );
        }

        return TaskResult.success(
                task.taskId(),
                response.results()
        );
    }
}