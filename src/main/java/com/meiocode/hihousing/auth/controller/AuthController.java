package com.meiocode.hihousing.auth.controller;

import com.meiocode.hihousing.auth.dto.LoginRequest;
import com.meiocode.hihousing.auth.dto.LoginResponse;
import com.meiocode.hihousing.auth.service.AuthService;
import com.meiocode.hihousing.common.api.ApiResponse;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // POST /api/auth/login
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(
            @Valid @RequestBody LoginRequest request
    ) {
        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(
                ApiResponse.success("Login successful", response)
        );
    }
}
