package com.meiocode.hihousing.ai.memory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

import com.meiocode.hihousing.ai.dto.AiContext;
import com.meiocode.hihousing.profile.dto.UserProfileResponse;
import com.meiocode.hihousing.profile.service.UserProfileService;
import com.meiocode.hihousing.conversation.state.dto.ConversationStateResponse;
import com.meiocode.hihousing.conversation.state.service.ConversationStateService;

import org.springframework.stereotype.Component;

@Component
public class MemoryManager {

    private final UserProfileService userProfileService;
    private final ConversationStateService conversationStateService;

    public MemoryManager(
            UserProfileService userProfileService,
            ConversationStateService conversationStateService
    ) {
        this.userProfileService = userProfileService;
        this.conversationStateService = conversationStateService;
    }

    public AiContext loadContext(
            Long userId,
            Long conversationId
    ) {

        // 1. Load long-term user preferences
        UserProfileResponse profile = userProfileService
                .getProfile(userId)
                .orElse(null);

        JsonNode explicitPreferences = profile != null
                ? profile.explicitPreferences()
                : emptyObject();

        JsonNode inferredPreferences = profile != null
                ? profile.inferredPreferences()
                : emptyObject();

        // 2. Load current conversation state
        ConversationStateResponse conversationState =
                conversationStateService.getState(conversationId);

        // 3. Build unified AI context
        return new AiContext(
                explicitPreferences,
                inferredPreferences,
                conversationState.state()
        );
    }

    private JsonNode emptyObject() {
        return JsonNodeFactory.instance.objectNode();
    }
}
