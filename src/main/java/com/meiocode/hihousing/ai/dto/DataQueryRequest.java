package com.meiocode.hihousing.ai.dto;

import java.util.Map;

public record DataQueryRequest(
    String intent,
    Map<String, Object> parameters
) {
}
