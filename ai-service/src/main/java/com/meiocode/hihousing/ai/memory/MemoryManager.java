package com.meiocode.hihousing.ai.memory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.meiocode.hihousing.ai.client.*;
import com.meiocode.hihousing.ai.dto.AiContext;
import org.springframework.stereotype.Component;

@Component
public class MemoryManager {
    private final UserProfileServiceClient profileClient;
    private final ConversationServiceClient conversationClient;

    public MemoryManager(UserProfileServiceClient p, ConversationServiceClient c) {
        profileClient = p;
        conversationClient = c;
    }

    public AiContext loadContext(Long userId, Long conversationId, String token) {
        var profile = profileClient.getProfile(token);
        var state = conversationClient.getState(conversationId, token);
        JsonNode explicit = profile == null ? empty() : profile.explicitPreferences();
        JsonNode inferred = profile == null ? empty() : profile.inferredPreferences();
        return new AiContext(explicit == null ? empty() : explicit, inferred == null ? empty() : inferred,
                state.state());
    }

    private JsonNode empty() {
        return JsonNodeFactory.instance.objectNode();
    }
}
