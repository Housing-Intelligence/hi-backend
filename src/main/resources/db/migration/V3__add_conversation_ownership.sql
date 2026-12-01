-- Delete existing test conversations and messages to avoid foreign key constraint violations.
DELETE FROM conversations;

-- Add ownership column.
ALTER TABLE conversations
ADD COLUMN user_id BIGINT NOT NULL;

-- Add foreign key to users.
ALTER TABLE conversations
ADD CONSTRAINT fk_conversations_user
FOREIGN KEY (user_id)
REFERENCES users(id)
ON DELETE CASCADE;

-- Index for listing a user's conversations.
CREATE INDEX idx_conversations_user_updated
ON conversations (user_id, updated_at DESC, id DESC);