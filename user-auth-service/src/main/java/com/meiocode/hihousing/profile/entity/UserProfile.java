package com.meiocode.hihousing.profile.entity;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;

@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        name = "explicit_preferences",
        columnDefinition = "jsonb",
        nullable = false
    )
    private JsonNode explicitPreferences;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        name = "inferred_preferences",
        columnDefinition = "jsonb",
        nullable = false
    )
    private JsonNode inferredPreferences;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected UserProfile() {
    }

    public UserProfile(Long userId, JsonNode explicitPreferences,
                       JsonNode inferredPreferences) {
        this.userId = userId;
        this.explicitPreferences = explicitPreferences;
        this.inferredPreferences = inferredPreferences;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public Long getUserId() {
        return userId;
    }

    public JsonNode getExplicitPreferences() {
        return explicitPreferences;
    }

    public void setExplicitPreferences(JsonNode explicitPreferences) {
        this.explicitPreferences = explicitPreferences;
    }

    public JsonNode getInferredPreferences() {
        return inferredPreferences;
    }

    public void setInferredPreferences(JsonNode inferredPreferences) {
        this.inferredPreferences = inferredPreferences;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}