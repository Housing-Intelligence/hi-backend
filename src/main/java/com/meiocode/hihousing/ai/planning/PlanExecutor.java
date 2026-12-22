package com.meiocode.hihousing.ai.planning;

import com.meiocode.hihousing.ai.client.DataQueryClient;
import com.meiocode.hihousing.ai.client.SemanticSearchClient;
import com.meiocode.hihousing.ai.dto.DataQueryRequest;
import com.meiocode.hihousing.ai.dto.DataQueryResponse;
import com.meiocode.hihousing.ai.dto.SemanticSearchRequest;
import com.meiocode.hihousing.ai.dto.SemanticSearchResponse;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.planning.dto.ExecutionPlan;
import com.meiocode.hihousing.ai.planning.dto.RequirementTask;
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
            SemanticSearchClient semanticSearchClient) {
        this.dataQueryClient = dataQueryClient;
        this.semanticSearchClient = semanticSearchClient;
    }

    public List<TaskResult> execute(ExecutionPlan plan) {

        List<TaskResult> results = new ArrayList<>();

        for (RequirementTask task : plan.tasks()) {
            try {
                results.add(executeTask(task));
            } catch (Exception e) {
                results.add(
                        TaskResult.failure(task.taskId(), e.getMessage()));
            }
        }

        return results;
    }

    private TaskResult executeTask(RequirementTask task) {

        if (task.requestMode() == RequestMode.DATA_QUERY) {
            return executeDataQuery(task);
        }

        if (task.requestMode() == RequestMode.SEMANTIC_SEARCH) {
            return executeSemanticSearch(task);
        }

        return TaskResult.failure(
                task.taskId(),
                "Unsupported task mode: " + task.requestMode());
    }

    private TaskResult executeDataQuery(RequirementTask task) {

        DataQueryRequest request = new DataQueryRequest(
                task.intent(),
                task.parameters());

        DataQueryResponse response = dataQueryClient.query(request);

        if (!response.success()) {
            return TaskResult.failure(
                    task.taskId(),
                    response.error());
        }

        return TaskResult.success(
                task.taskId(),
                response.data());
    }

    private TaskResult executeSemanticSearch(RequirementTask task) {

        SemanticSearchRequest request = new SemanticSearchRequest(
                task.query(),
                task.parameters());

        SemanticSearchResponse response = semanticSearchClient.search(request);

        if (!response.success()) {
            return TaskResult.failure(
                    task.taskId(),
                    response.error());
        }

        return TaskResult.success(
                task.taskId(),
                response.results());
    }
}
