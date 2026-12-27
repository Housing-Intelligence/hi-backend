# Service boundaries and request flow

```text
Browser
  |-- User/profile/auth ----------------------> User/Auth :10011
  |-- Conversation/message/state -------------> Conversation :10012
  |-- Chat -----------------------------------> AI :10013
                                                   |
                         +-------------------------+------------------+
                         |                                            |
                         v                                            v
                  User/Auth REST                              Conversation REST
                  (profile)                                  (ownership, history,
                                                             messages, state)

User/Auth -------- hi_user_db
Conversation ----- hi_conversation_db
AI --------------- hi_ai_db + Redis ChatMemory
```

## Ownership

| Data | Owner | Storage |
|---|---|---|
| User, password hash, profile | User/Auth | `hi_user_db` / `user_service` schema |
| Conversation, Message, ConversationState | Conversation | `hi_conversation_db` / `conversation_service` schema |
| ChatMemory | AI | Redis, key `hi:chat-memory:{conversationId}` |
| Intent analysis / answer orchestration | AI | Stateless service logic |

Conversation keeps `user_id` as a scalar. There is no cross-database User FK or User JPA mapping. Message and ConversationState remain owned by Conversation and retain their conversation foreign keys.

## Chat request sequence

1. AI independently validates the caller JWT and reads `userId`.
2. AI asks Conversation Service to confirm ownership and restore recent messages if Redis is empty.
3. AI loads user profile from User/Auth and conversation state from Conversation.
4. AI persists the user message through Conversation REST.
5. The original pipeline runs: RequestAnalyzer -> StateUpdateCoordinator -> IntentRouter -> Data Query / Semantic Search handlers -> AnswerGenerator.
6. State changes and the assistant message are persisted through Conversation REST; ChatMemory is updated in Redis.

The AI-to-Conversation assistant-message endpoint and User/Auth-to-Conversation account-cleanup endpoint require both a valid caller JWT and `X-Internal-Service-Key`.

## Security and trade-offs

- User/Auth issues HS256 JWTs. Conversation and AI validate the signature locally using the same Base64 secret; no Gateway trust is assumed.
- A shared HMAC secret is intentionally simple for this stage. Rotate it consistently across all services; consider asymmetric signing and JWKS when the deployment grows.
- The account deletion flow calls Conversation Service before deleting the user, replacing the old cross-service FK cascade. It is not a distributed transaction; production systems should make this cleanup retryable/idempotent.
- PostgreSQL is one shared server. User/Auth, Conversation and AI have separate databases and separate login roles. AI connects to its own database using JDBC; it has no JPA entities or Flyway migrations yet because its current persistent memory is Redis ChatMemory.
- Data Query and Semantic Search are unchanged mock clients because no real external API implementation or credentials were included in the source archive.
