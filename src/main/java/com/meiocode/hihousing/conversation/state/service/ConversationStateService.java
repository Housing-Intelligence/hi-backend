package com.meiocode.hihousing.conversation.state.service;

import com.meiocode.hihousing.conversation.state.dto.ConversationStateResponse;
import com.meiocode.hihousing.conversation.state.dto.UpdateConversationStateRequest;

public interface ConversationStateService {

    ConversationStateResponse getState(Long conversationId);

    ConversationStateResponse updateState(
            Long conversationId,
            UpdateConversationStateRequest request
    );

    ConversationStateResponse resetState(Long conversationId);

    ConversationStateResponse completeTask(Long conversationId);
}