package com.meiocode.hihousing.conversation.state.controller;

import com.meiocode.hihousing.common.api.ApiResponse;
import com.meiocode.hihousing.conversation.repository.ConversationRepository;
import com.meiocode.hihousing.conversation.state.dto.ConversationStateResponse;
import com.meiocode.hihousing.conversation.state.dto.UpdateConversationStateRequest;
import com.meiocode.hihousing.conversation.state.service.ConversationStateService;
import com.meiocode.hihousing.user.security.AppUserPrincipal;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/conversations/{conversationId}/state")
public class ConversationStateController {

    private final ConversationStateService conversationStateService;
    private final ConversationRepository conversationRepository;

    public ConversationStateController(
            ConversationStateService conversationStateService,
            ConversationRepository conversationRepository
    ) {
        this.conversationStateService = conversationStateService;
        this.conversationRepository = conversationRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<ConversationStateResponse>> getState(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal AppUserPrincipal principal
    ) {
        Long userId = principal.getUserId();

        verifyOwnership(conversationId, userId);

        ConversationStateResponse response =
                conversationStateService.getState(conversationId);

        return ResponseEntity.ok(
                ApiResponse.success("Conversation state retrieved successfully", response)
        );
    }

    @PutMapping
    public ResponseEntity<ApiResponse<ConversationStateResponse>> updateState(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody UpdateConversationStateRequest request
    ) {
        Long userId = principal.getUserId();

        verifyOwnership(conversationId, userId);

        ConversationStateResponse response =
                conversationStateService.updateState(conversationId, request);

        return ResponseEntity.ok(
                ApiResponse.success("Conversation state updated successfully", response)
        );
    }

    @PostMapping("/reset")
    public ResponseEntity<ApiResponse<ConversationStateResponse>> resetState(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal AppUserPrincipal principal
    ) {
        Long userId = principal.getUserId();

        verifyOwnership(conversationId, userId);

        ConversationStateResponse response =
                conversationStateService.resetState(conversationId);

        return ResponseEntity.ok(
                ApiResponse.success("Conversation state reset successfully", response)
        );
    }

    @PostMapping("/complete")
    public ResponseEntity<ApiResponse<ConversationStateResponse>> completeTask(
            @PathVariable Long conversationId,
            @AuthenticationPrincipal AppUserPrincipal principal
    ) {
        Long userId = principal.getUserId();

        verifyOwnership(conversationId, userId);

        ConversationStateResponse response =
                conversationStateService.completeTask(conversationId);

        return ResponseEntity.ok(
                ApiResponse.success("Conversation task completed successfully", response)
        );
    }

    private void verifyOwnership(Long conversationId, Long userId) {

        boolean owned = conversationRepository
                .existsByIdAndUserId(conversationId, userId);

        if (!owned) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Conversation not found: " + conversationId
            );
        }
    }
}
