package com.meiocode.hihousing.ai.dto;

import com.meiocode.hihousing.message.dto.MessageResponse;

public record ChatResponse(
        Long conversationId,
        MessageResponse userMessage,
        MessageResponse assistantMessage
) {
}
