package com.meiocode.hihousing.conversation.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.meiocode.hihousing.conversation.entity.Conversation;

public interface ConversationRepository
        extends JpaRepository<Conversation, Long> {

    // Query all conversations for the current user
    List<Conversation> findAllByUserIdOrderByUpdatedAtDescIdDesc(Long userId);

    // Query a specific conversation and verify ownership
    Optional<Conversation> findByIdAndUserId(
            Long id,
            Long userId);

    boolean existsByIdAndUserId(Long id, Long userId);

    List<Conversation> findAllByUserId(Long userId);
}
