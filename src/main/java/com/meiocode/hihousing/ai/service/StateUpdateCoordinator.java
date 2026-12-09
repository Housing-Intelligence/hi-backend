package com.meiocode.hihousing.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.conversation.state.dto.ConversationStateResponse;
import com.meiocode.hihousing.conversation.state.dto.UpdateConversationStateRequest;
import com.meiocode.hihousing.conversation.state.service.ConversationStateService;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class StateUpdateCoordinator {

    private final ConversationStateService conversationStateService;
    private final ObjectMapper objectMapper;

    public StateUpdateCoordinator(
            ConversationStateService conversationStateService,
            ObjectMapper objectMapper) {
        this.conversationStateService = conversationStateService;
        this.objectMapper = objectMapper;
    }

    /**
     * Applies explicit housing search updates extracted by RequestAnalyzer.
     */
    public Optional<ConversationStateResponse> updateIfNeeded(
            Long conversationId,
            RequestAnalysis analysis) {

        Map<String, Object> stateUpdates = analysis.stateUpdates();

        // No explicit changes: keep the current state unchanged.
        if (stateUpdates == null || stateUpdates.isEmpty()) {
            return Optional.empty();
        }

        // Convert extracted updates into the JSON structure expected by the state service.
        JsonNode searchCriteria = objectMapper.valueToTree(stateUpdates);

        UpdateConversationStateRequest request =
                new UpdateConversationStateRequest(searchCriteria);

        ConversationStateResponse response =
                conversationStateService.updateState(conversationId, request);

        return Optional.of(response);
    }
}
