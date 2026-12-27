package com.meiocode.hihousing.message.controller;

import com.meiocode.hihousing.common.api.ApiResponse;
import com.meiocode.hihousing.message.dto.MessageResponse;
import com.meiocode.hihousing.message.service.MessageService;
import com.meiocode.hihousing.user.security.AppUserPrincipal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/internal/conversations/{conversationId}/messages")
public class InternalMessageController {
    private final MessageService service;
    private final byte[] internalKey;

    public InternalMessageController(MessageService service, @Value("${app.internal-api-key}") String key) {
        this.service = service;
        this.internalKey = key.getBytes(StandardCharsets.UTF_8);
    }

    @PostMapping("/assistant")
    public ResponseEntity<ApiResponse<MessageResponse>> saveAssistant(@PathVariable Long conversationId,
            @AuthenticationPrincipal AppUserPrincipal principal,
            @RequestHeader("X-Internal-Service-Key") String supplied, @RequestBody Map<String, String> body) {
        if (!MessageDigest.isEqual(internalKey, supplied.getBytes(StandardCharsets.UTF_8)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid service credential");
        return ResponseEntity.ok(ApiResponse.success("Assistant message saved",
                service.saveAssistantMessage(conversationId, principal.getUserId(), body.get("content"))));
    }
}
