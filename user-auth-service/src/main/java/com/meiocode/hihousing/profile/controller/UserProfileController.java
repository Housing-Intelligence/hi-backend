package com.meiocode.hihousing.profile.controller;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.meiocode.hihousing.profile.dto.UpdateUserProfileRequest;
import com.meiocode.hihousing.profile.dto.UserProfileResponse;
import com.meiocode.hihousing.profile.service.UserProfileService;
import com.meiocode.hihousing.user.security.AppUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.meiocode.hihousing.common.api.ApiResponse;

@RestController
@RequestMapping("/users/me/profile")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(
            UserProfileService userProfileService
    ) {
        this.userProfileService = userProfileService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> getProfile(
            @AuthenticationPrincipal AppUserPrincipal principal
    ) {
        Long userId = principal.getUserId();

        UserProfileResponse response = userProfileService
                .getProfile(userId)
                .orElseGet(() -> new UserProfileResponse(
                        userId,
                        JsonNodeFactory.instance.objectNode(),
                        JsonNodeFactory.instance.objectNode(),
                        null,
                        null
                ));

        return ResponseEntity.ok(
                ApiResponse.success("Profile retrieved successfully", response)
        );
    }

    @PutMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateProfile(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @Valid @RequestBody UpdateUserProfileRequest request
    ) {
        Long userId = principal.getUserId();

        UserProfileResponse response =
                userProfileService.updateProfile(userId, request);

        return ResponseEntity.ok(
                ApiResponse.success("Profile updated successfully", response)
        );
    }
}
