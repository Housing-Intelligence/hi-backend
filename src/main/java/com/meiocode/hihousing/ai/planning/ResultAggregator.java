package com.meiocode.hihousing.ai.planning;

import com.meiocode.hihousing.ai.planning.dto.AggregatedResult;
import com.meiocode.hihousing.ai.planning.dto.TaskResult;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ResultAggregator {

    public AggregatedResult aggregate(List<TaskResult> results) {

        if (results == null || results.isEmpty()) {
            return new AggregatedResult(
                    false,
                    List.of(),
                    List.of("No task results available.")
            );
        }

        List<String> errors = results.stream()
                .filter(result -> !result.success())
                .map(TaskResult::error)
                .toList();

        boolean success = errors.isEmpty();

        return new AggregatedResult(
                success,
                results,
                errors
        );
    }
}
