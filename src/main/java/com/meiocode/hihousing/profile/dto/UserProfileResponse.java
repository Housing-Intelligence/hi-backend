package com.meiocode.hihousing.profile.dto;

import com.fasterxml.jackson.databind.JsonNode;

import java.time.Instant;

public record UserProfileResponse(
        Long userId,
        JsonNode explicitPreferences,
        JsonNode inferredPreferences,
        Instant createdAt,
        Instant updatedAt
) {
}