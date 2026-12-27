package com.meiocode.hihousing.ai.client;

import com.meiocode.hihousing.common.api.ApiResponse;
import com.meiocode.hihousing.profile.dto.UserProfileResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class UserProfileServiceClient {
    private final RestClient client;

    public UserProfileServiceClient(RestClient.Builder b, @Value("${services.user-auth.base-url}") String url) {
        client = b.baseUrl(url).build();
    }

    public UserProfileResponse getProfile(String token) {
        return client.get().uri("/users/me/profile").header("Authorization", "Bearer " + token).retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<UserProfileResponse>>() {
                }).data();
    }
}
