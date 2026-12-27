package com.meiocode.hihousing.user.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.meiocode.hihousing.user.dto.CreateUserRequest;
import com.meiocode.hihousing.user.dto.UpdateUserRequest;
import com.meiocode.hihousing.user.dto.UserResponse;
import com.meiocode.hihousing.user.entity.User;
import com.meiocode.hihousing.user.repository.UserRepository;
import com.meiocode.hihousing.client.ConversationDataClient;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ConversationDataClient conversationDataClient;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            ConversationDataClient conversationDataClient) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.conversationDataClient = conversationDataClient;
    }

    // Create user
    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        String passwordHash = passwordEncoder.encode(request.password());

        User user = new User(
                email,
                request.username().trim(),
                passwordHash);

        // .save() will persist the user and return the saved entity
        User savedUser = userRepository.save(user);

        return toResponse(savedUser);
    }

    // Get current user
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(Long userId) {

        User user = findUserById(userId);

        return toResponse(user);
    }

    // Update current user profile
    @Transactional
    public UserResponse updateCurrentUser(
            Long userId,
            UpdateUserRequest request) {

        User user = findUserById(userId);

        String email = normalizeEmail(request.email());

        boolean emailUsedByAnotherUser = userRepository.findByEmailIgnoreCase(email)
                .filter(existing -> !existing.getId().equals(userId))
                .isPresent();

        if (emailUsedByAnotherUser) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email already exists");
        }

        user.updateProfile(
                email,
                request.username().trim());

        User updatedUser = userRepository.save(user);

        return toResponse(updatedUser);
    }

    // Delete current user
    @Transactional
    public void deleteCurrentUser(Long userId, String jwt) {

        User user = findUserById(userId);

        // Preserve the monolith cascade-delete behavior across service-owned schemas.
        conversationDataClient.deleteUserConversations(userId, jwt);
        userRepository.delete(user);
    }

    private User findUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private UserResponse toResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getUsername(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }
}