package com.meiocode.hihousing.profile.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;

public record UpdateUserProfileRequest(
        @NotNull(message = "Explicit preferences are required")
        JsonNode explicitPreferences
) {
}