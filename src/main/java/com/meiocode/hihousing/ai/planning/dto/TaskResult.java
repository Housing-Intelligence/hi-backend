package com.meiocode.hihousing.ai.planning.dto;

public record TaskResult(
        String taskId,
        boolean success,
        Object data,
        String error
) {
    public static TaskResult success(String taskId, Object data) {
        return new TaskResult(taskId, true, data, null);
    }

    public static TaskResult failure(String taskId, String error) {
        return new TaskResult(taskId, false, null, error);
    }
}
