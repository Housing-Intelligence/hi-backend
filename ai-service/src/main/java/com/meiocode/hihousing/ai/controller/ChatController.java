package com.meiocode.hihousing.ai.controller;

import com.meiocode.hihousing.ai.dto.*;
import com.meiocode.hihousing.ai.service.ChatService;
import com.meiocode.hihousing.common.api.ApiResponse;
import com.meiocode.hihousing.user.security.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/conversations")
public class ChatController {
    private final ChatService service;

    public ChatController(ChatService s) {
        service = s;
    }

    @PostMapping("/{conversationId}/chat")
    public ResponseEntity<ApiResponse<ChatResponse>> chat(@PathVariable Long conversationId,
            @AuthenticationPrincipal AppUserPrincipal principal, @Valid @RequestBody ChatRequest request,
            HttpServletRequest http) {
        String auth = http.getHeader("Authorization");
        return ResponseEntity.ok(ApiResponse.success("Chat completed",
                service.chat(conversationId, principal.getUserId(), request, auth.substring(7))));
    }
}
