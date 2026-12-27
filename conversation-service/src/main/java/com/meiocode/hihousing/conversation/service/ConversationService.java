package com.meiocode.hihousing.conversation.service;

import com.meiocode.hihousing.conversation.dto.ConversationResponse;
import com.meiocode.hihousing.conversation.dto.CreateConversationRequest;
import com.meiocode.hihousing.conversation.dto.UpdateConversationRequest;

import java.util.List;

public interface ConversationService {

    ConversationResponse create(
            Long userId,
            CreateConversationRequest request
    );

    List<ConversationResponse> findAll(Long userId);

    ConversationResponse findById(Long id, Long userId);

    ConversationResponse update(
            Long id,
            Long userId,
            UpdateConversationRequest request
    );

    void delete(Long id, Long userId);

    void deleteAllForUser(Long userId);
}