package com.meiocode.hihousing.user.controller;

import com.meiocode.hihousing.common.api.ApiResponse;
import com.meiocode.hihousing.user.dto.CreateUserRequest;
import com.meiocode.hihousing.user.dto.UpdateUserRequest;
import com.meiocode.hihousing.user.dto.UserResponse;
import com.meiocode.hihousing.user.security.AppUserPrincipal;
import com.meiocode.hihousing.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // POST /api/users - Public registration
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(
            @Valid @RequestBody CreateUserRequest request) {

        UserResponse user = userService.createUser(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("User created successfully", user));
    }

    // GET /api/users/me
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal AppUserPrincipal principal) {

        UserResponse user = userService.getCurrentUser(principal.getUserId());

        return ResponseEntity.ok(
                ApiResponse.success("User retrieved successfully", user));
    }

    // PUT /api/users/me
    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateCurrentUser(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody UpdateUserRequest request) {

        UserResponse user = userService.updateCurrentUser(
                principal.getUserId(), request);

        return ResponseEntity.ok(
                ApiResponse.success("User updated successfully", user));
    }

    // DELETE /api/users/me
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteCurrentUser(
            @AuthenticationPrincipal AppUserPrincipal principal,
            HttpServletRequest request) {

        String authorization = request.getHeader("Authorization");
        userService.deleteCurrentUser(principal.getUserId(), authorization.substring(7));

        return ResponseEntity.ok(
                ApiResponse.success("User deleted successfully", null));
    }
}
