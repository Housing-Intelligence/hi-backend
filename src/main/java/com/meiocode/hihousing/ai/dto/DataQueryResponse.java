package com.meiocode.hihousing.ai.dto;

import java.util.Map;

public record DataQueryResponse(
        boolean success,
        Map<String, Object> data,
        String error
) {

    public static DataQueryResponse success(
            Map<String, Object> data) {

        return new DataQueryResponse(
                true,
                data,
                null
        );
    }

    public static DataQueryResponse failure(
            String error) {

        return new DataQueryResponse(
                false,
                null,
                error
        );
    }
}