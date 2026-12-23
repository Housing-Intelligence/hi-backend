package com.meiocode.hihousing.profile.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.meiocode.hihousing.profile.dto.UpdateUserProfileRequest;
import com.meiocode.hihousing.profile.dto.UserProfileResponse;
import com.meiocode.hihousing.profile.entity.UserProfile;
import com.meiocode.hihousing.profile.repository.UserProfileRepository;
import com.meiocode.hihousing.profile.validation.PreferenceValidator;

import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final ObjectMapper objectMapper;
    private final PreferenceValidator preferenceValidator;

    public UserProfileServiceImpl(
            UserProfileRepository userProfileRepository,
            ObjectMapper objectMapper,
            PreferenceValidator preferenceValidator) {
        this.userProfileRepository = userProfileRepository;
        this.objectMapper = objectMapper;
        this.preferenceValidator = preferenceValidator;
    }

    @Override
    @Transactional
    public Optional<UserProfileResponse> getProfile(Long userId) {
        return userProfileRepository.findById(userId)
                .map(this::toResponse);
    }

    @Override
    @Transactional
    public UserProfileResponse updateProfile(
            Long userId,
            UpdateUserProfileRequest request) {
        JsonNode updates = request.explicitPreferences();

        if (updates == null || !updates.isObject()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Explicit preferences must be a JSON object");
        }

        // Validate preference fields and types
        preferenceValidator.validate(updates);

        // Find existing profile or create a new one, lazy load
        UserProfile profile = userProfileRepository.findById(userId)
                .orElseGet(() -> new UserProfile(
                        userId,
                        objectMapper.createObjectNode(),
                        objectMapper.createObjectNode()));

        // Merge preferences
        ObjectNode currentPreferences = profile.getExplicitPreferences() instanceof ObjectNode existing
                ? existing.deepCopy()
                : objectMapper.createObjectNode();

        merge(currentPreferences, (ObjectNode) updates);

        // Validate the final merged preferences
        preferenceValidator.validate(currentPreferences);

        profile.setExplicitPreferences(currentPreferences);

        // Save
        UserProfile savedProfile = userProfileRepository.save(profile);

        return toResponse(savedProfile);
    }

    private void merge(ObjectNode target, ObjectNode updates) {
        Iterator<Map.Entry<String, JsonNode>> fields = updates.properties().iterator();

        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();

            String key = field.getKey();
            JsonNode newValue = field.getValue();

            // Explicit null means remove this field.
            if (newValue.isNull()) {
                target.remove(key);
                continue;
            }

            // Nested objects are recursively merged.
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
                continue;
            }

            // Arrays and primitive values are replaced.
            target.set(key, newValue.deepCopy());
        }
    }

    private UserProfileResponse toResponse(UserProfile profile) {
        return new UserProfileResponse(
                profile.getUserId(),
                profile.getExplicitPreferences(),
                profile.getInferredPreferences(),
                profile.getCreatedAt(),
                profile.getUpdatedAt());
    }
}