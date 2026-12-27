package com.meiocode.hihousing.ai.client;

import com.meiocode.hihousing.common.api.ApiResponse;
import com.meiocode.hihousing.conversation.dto.ConversationResponse;
import com.meiocode.hihousing.conversation.state.dto.*;
import com.meiocode.hihousing.message.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.util.List;
import java.util.Map;

@Component
public class ConversationServiceClient {
    private final RestClient client;
    private final String internalKey;

    public ConversationServiceClient(RestClient.Builder b, @Value("${services.conversation.base-url}") String url,
            @Value("${services.internal-api-key}") String internalKey) {
        client = b.baseUrl(url).build();
        this.internalKey = internalKey;
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    public ConversationResponse getConversation(Long id, String token) {
        return client.get().uri("/conversations/{id}", id).header("Authorization", bearer(token)).retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<ConversationResponse>>() {
                }).data();
    }

    public List<MessageResponse> getMessages(Long id, String token) {
        return client.get().uri("/conversations/{id}/messages", id).header("Authorization", bearer(token)).retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<List<MessageResponse>>>() {
                }).data();
    }

    public MessageResponse createUserMessage(Long id, String content, String token) {
        return client.post().uri("/conversations/{id}/messages", id).header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("content", content)).retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<MessageResponse>>() {
                }).data();
    }

    public MessageResponse saveAssistantMessage(Long id, String content, String token) {
        return client.post().uri("/internal/conversations/{id}/messages/assistant", id)
                .header("Authorization", bearer(token)).header("X-Internal-Service-Key", internalKey)
                .contentType(MediaType.APPLICATION_JSON).body(Map.of("content", content)).retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<MessageResponse>>() {
                }).data();
    }

    public ConversationStateResponse getState(Long id, String token) {
        return client.get().uri("/conversations/{id}/state", id).header("Authorization", bearer(token)).retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<ConversationStateResponse>>() {
                }).data();
    }

    public ConversationStateResponse updateState(Long id, UpdateConversationStateRequest req, String token) {
        return client.put().uri("/conversations/{id}/state", id).header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON).body(req).retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<ConversationStateResponse>>() {
                }).data();
    }
}
