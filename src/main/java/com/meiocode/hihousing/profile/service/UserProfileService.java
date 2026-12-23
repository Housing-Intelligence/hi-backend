package com.meiocode.hihousing.profile.service;

import com.meiocode.hihousing.profile.dto.UpdateUserProfileRequest;
import com.meiocode.hihousing.profile.dto.UserProfileResponse;

import java.util.Optional;

public interface UserProfileService {

    Optional<UserProfileResponse> getProfile(Long userId);

    UserProfileResponse updateProfile(
            Long userId,
            UpdateUserProfileRequest request
    );
}