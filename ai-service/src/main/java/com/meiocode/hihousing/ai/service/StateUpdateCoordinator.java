package com.meiocode.hihousing.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meiocode.hihousing.ai.client.ConversationServiceClient;
import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.conversation.state.dto.*;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.Optional;

@Service
public class StateUpdateCoordinator {
    private final ConversationServiceClient client;
    private final ObjectMapper mapper;

    public StateUpdateCoordinator(ConversationServiceClient c, ObjectMapper m) {
        client = c;
        mapper = m;
    }

    public Optional<ConversationStateResponse> updateIfNeeded(Long id, RequestAnalysis analysis, String token) {
        Map<String, Object> updates = analysis.stateUpdates();
        if (updates == null || updates.isEmpty())
            return Optional.empty();
        JsonNode criteria = mapper.valueToTree(updates);
        return Optional.of(client.updateState(id, new UpdateConversationStateRequest(criteria), token));
    }
}
