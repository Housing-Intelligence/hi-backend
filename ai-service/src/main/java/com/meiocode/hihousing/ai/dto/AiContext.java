package com.meiocode.hihousing.ai.dto;

import com.fasterxml.jackson.databind.JsonNode;

public record AiContext(
        JsonNode explicitPreferences,
        JsonNode inferredPreferences,
        JsonNode conversationState
) {
}
