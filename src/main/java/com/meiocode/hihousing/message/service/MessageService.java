
package com.meiocode.hihousing.message.service;

import com.meiocode.hihousing.message.dto.CreateMessageRequest;
import com.meiocode.hihousing.message.dto.MessageResponse;

import java.util.List;

public interface MessageService {

    MessageResponse create(
            Long conversationId,
            Long userId,
            CreateMessageRequest request
    );

    List<MessageResponse> findByConversationId(
            Long conversationId,
            Long userId
    );

    MessageResponse saveAssistantMessage(
            Long conversationId,
            Long userId,
            String content
    );
}
