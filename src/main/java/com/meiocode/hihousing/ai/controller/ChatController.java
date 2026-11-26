
package com.meiocode.hihousing.ai.controller;

import com.meiocode.hihousing.ai.dto.ChatRequest;
import com.meiocode.hihousing.ai.dto.ChatResponse;
import com.meiocode.hihousing.ai.service.ChatService;
import com.meiocode.hihousing.common.api.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/conversations")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/{conversationId}/chat")
    public ResponseEntity<ApiResponse<ChatResponse>> chat(
            @PathVariable Long conversationId,
            @Valid @RequestBody ChatRequest request) {

        ChatResponse response = chatService.chat(
                conversationId,
                request
        );

        return ResponseEntity.ok(
                ApiResponse.success("Chat completed", response)
        );
    }
}
