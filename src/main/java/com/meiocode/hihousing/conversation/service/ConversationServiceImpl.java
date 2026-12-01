package com.meiocode.hihousing.conversation.service;

import com.meiocode.hihousing.conversation.dto.ConversationResponse;
import com.meiocode.hihousing.conversation.dto.CreateConversationRequest;
import com.meiocode.hihousing.conversation.dto.UpdateConversationRequest;
import com.meiocode.hihousing.conversation.entity.Conversation;
import com.meiocode.hihousing.conversation.repository.ConversationRepository;
import com.meiocode.hihousing.user.entity.User;
import com.meiocode.hihousing.user.repository.UserRepository;

import jakarta.transaction.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;

    public ConversationServiceImpl(
            ConversationRepository conversationRepository,
            UserRepository userRepository
    ) {
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public ConversationResponse create(
            Long userId,
            CreateConversationRequest request
    ) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + userId
                ));

        Conversation conversation =
                new Conversation(request.title().trim(), user);

        Conversation saved = conversationRepository.save(conversation);

        return toResponse(saved);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<ConversationResponse> findAll(Long userId) {

        return conversationRepository
                .findAllByUserIdOrderByUpdatedAtDescIdDesc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public ConversationResponse findById(Long id, Long userId) {

        Conversation conversation = getConversation(id, userId);

        return toResponse(conversation);
    }

    @Override
    public ConversationResponse update(
            Long id,
            Long userId,
            UpdateConversationRequest request
    ) {
        Conversation conversation = getConversation(id, userId);

        conversation.updateTitle(request.title().trim());

        return toResponse(conversation);
    }

    @Override
    public void delete(Long id, Long userId) {

        Conversation conversation = getConversation(id, userId);

        conversationRepository.delete(conversation);
    }

    private Conversation getConversation(Long id, Long userId) {

        return conversationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Conversation not found: " + id
                ));
    }

    private ConversationResponse toResponse(Conversation conversation) {

        return new ConversationResponse(
                conversation.getId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt()
        );
    }
}