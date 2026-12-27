package com.meiocode.hihousing.conversation.state.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;

public record UpdateConversationStateRequest(

        @NotNull(message = "Search criteria are required")
        JsonNode searchCriteria

) {
}
