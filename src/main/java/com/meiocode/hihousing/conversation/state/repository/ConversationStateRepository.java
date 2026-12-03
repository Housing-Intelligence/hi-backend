package com.meiocode.hihousing.conversation.state.repository;

import com.meiocode.hihousing.conversation.state.entity.ConversationState;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConversationStateRepository
        extends JpaRepository<ConversationState, Long> {
}