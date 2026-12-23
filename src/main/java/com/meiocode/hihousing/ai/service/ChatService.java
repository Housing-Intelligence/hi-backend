package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.dto.ChatRequest;
import com.meiocode.hihousing.ai.dto.ChatResponse;

public interface ChatService {

    ChatResponse chat(
            Long conversationId,
            Long userId,
            ChatRequest request);
}
