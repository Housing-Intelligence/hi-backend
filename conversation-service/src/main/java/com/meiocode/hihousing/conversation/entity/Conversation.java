package com.meiocode.hihousing.conversation.entity;
import java.time.Instant;
import jakarta.persistence.*;
@Entity @Table(name="conversations")
public class Conversation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="user_id",nullable=false) private Long userId;
 @Column(nullable=false,length=255) private String title;
 @Column(name="created_at",nullable=false,updatable=false) private Instant createdAt;
 @Column(name="updated_at",nullable=false) private Instant updatedAt;
 protected Conversation() {}
 public Conversation(String title, Long userId){this.title=title;this.userId=userId;}
 @PrePersist protected void onCreate(){Instant now=Instant.now();createdAt=now;updatedAt=now;}
 @PreUpdate protected void onUpdate(){updatedAt=Instant.now();}
 public void updateTitle(String title){this.title=title;}
 public Long getId(){return id;} public Long getUserId(){return userId;} public String getTitle(){return title;} public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public void markUpdated(){updatedAt=Instant.now();}
}
