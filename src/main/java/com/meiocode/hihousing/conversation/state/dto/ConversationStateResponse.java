package com.meiocode.hihousing.conversation.state.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;

public record ConversationStateResponse(
        Long conversationId,
        JsonNode state,
        Instant createdAt,
        Instant updatedAt
) {
}