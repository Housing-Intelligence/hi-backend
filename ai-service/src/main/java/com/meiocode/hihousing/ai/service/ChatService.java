package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.dto.*;

public interface ChatService {
    ChatResponse chat(Long conversationId, Long userId, ChatRequest request, String authorizationToken);
}
