package com.meiocode.hihousing.conversation.state.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.meiocode.hihousing.conversation.state.dto.ConversationStateResponse;
import com.meiocode.hihousing.conversation.state.dto.UpdateConversationStateRequest;
import com.meiocode.hihousing.conversation.state.entity.ConversationState;
import com.meiocode.hihousing.conversation.state.repository.ConversationStateRepository;
import com.meiocode.hihousing.conversation.state.validation.ConversationStateValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConversationStateServiceImpl
        implements ConversationStateService {

    private final ConversationStateRepository stateRepository;
    private final ConversationStateValidator validator;
    private final ObjectMapper objectMapper;

    public ConversationStateServiceImpl(
            ConversationStateRepository stateRepository,
            ConversationStateValidator validator,
            ObjectMapper objectMapper) {
        this.stateRepository = stateRepository;
        this.validator = validator;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public ConversationStateResponse getState(Long conversationId) {
        return stateRepository.findById(conversationId)
                .map(this::toResponse)
                .orElseGet(() -> toEmptyResponse(conversationId));
    }

    @Override
    @Transactional
    public ConversationStateResponse updateState(
            Long conversationId,
            UpdateConversationStateRequest request) {
        if (request == null || request.searchCriteria() == null) {
            throw new IllegalArgumentException(
                    "Search criteria are required");
        }

        // Validate incoming data first.
        validator.validate(request.searchCriteria());

        ConversationState entity = stateRepository.findById(conversationId)
                .orElseGet(() -> new ConversationState(
                        conversationId,
                        createInitialState()));

        // Copy existing state to avoid modifying the original JSON object.
        ObjectNode updatedState = (ObjectNode) entity.getState().deepCopy();

        JsonNode existingCriteria = updatedState.get("searchCriteria");

        ObjectNode mergedCriteria;

        if (existingCriteria != null && existingCriteria.isObject()) {
            mergedCriteria = (ObjectNode) existingCriteria;
        } else {
            mergedCriteria = objectMapper.createObjectNode();
        }

        // Merge only searchCriteria. Task metadata remains unchanged.
        merge(mergedCriteria, (ObjectNode) request.searchCriteria());

        // Validate the final merged result.
        validator.validate(mergedCriteria);

        updatedState.set("searchCriteria", mergedCriteria);
        entity.setState(updatedState);

        ConversationState saved = stateRepository.save(entity);

        return toResponse(saved);
    }

    @Override
    @Transactional
    public ConversationStateResponse resetState(Long conversationId) {
        ConversationState entity = stateRepository.findById(conversationId)
                .orElseGet(() -> new ConversationState(
                        conversationId,
                        createInitialState()));

        // Reset current task and search criteria.
        // Message History is stored separately and is not affected.
        entity.setState(createInitialState());

        return toResponse(stateRepository.save(entity));
    }

    @Override
    @Transactional
    public ConversationStateResponse completeTask(Long conversationId) {
        ConversationState entity = stateRepository.findById(conversationId)
                .orElseGet(() -> new ConversationState(
                        conversationId,
                        createInitialState()));

        ObjectNode updatedState = (ObjectNode) entity.getState().deepCopy();
        ObjectNode task = (ObjectNode) updatedState.get("task");

        task.put("status", "COMPLETED");

        entity.setState(updatedState);

        return toResponse(stateRepository.save(entity));
    }

    private ObjectNode createInitialState() {
        ObjectNode root = objectMapper.createObjectNode();

        ObjectNode task = objectMapper.createObjectNode();
        task.put("type", "HOUSING_SEARCH");
        task.put("status", "ACTIVE");

        ObjectNode searchCriteria = objectMapper.createObjectNode();

        root.set("task", task);
        root.set("searchCriteria", searchCriteria);

        return root;
    }

    private void merge(ObjectNode target, ObjectNode updates) {
        updates.properties().forEach(entry -> {
            String key = entry.getKey();
            JsonNode newValue = entry.getValue();

            // Explicit null removes the field.
            if (newValue.isNull()) {
                target.remove(key);
                return;
            }

            if (newValue.isObject()) {
                JsonNode existingValue = target.get(key);

                ObjectNode targetChild;

                if (existingValue instanceof ObjectNode existingObject) {
                    targetChild = existingObject;
                } else {
                    targetChild = objectMapper.createObjectNode();
                    target.set(key, targetChild);
                }

                merge(targetChild, (ObjectNode) newValue);
                return;
            }

            // Arrays and primitive values replace existing values.
            target.set(key, newValue.deepCopy());
        });
    }

    private ConversationStateResponse toResponse(
            ConversationState entity) {
        return new ConversationStateResponse(
                entity.getConversationId(),
                entity.getState(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private ConversationStateResponse toEmptyResponse(
            Long conversationId) {
        return new ConversationStateResponse(
                conversationId,
                createInitialState(),
                null,
                null);
    }
}
