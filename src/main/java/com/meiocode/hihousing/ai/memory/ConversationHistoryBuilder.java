package com.meiocode.hihousing.ai.memory;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.UserMessage;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class ConversationHistoryBuilder {

    /**
     * Convert ChatMemory messages into readable conversation history.
     *
     * Only User and Assistant messages are included.
     * The current user message should not be added to memory
     * before calling this method.
     */
    public String build(List<ChatMessage> messages) {

        if (messages == null || messages.isEmpty()) {
            return "";
        }

        return messages.stream()
                .map(this::formatMessage)
                .filter(text -> !text.isBlank())
                .collect(Collectors.joining("\n"));
    }

    private String formatMessage(ChatMessage message) {

        if (message instanceof UserMessage userMessage) {
            return "User: " + userMessage.singleText();
        }

        if (message instanceof AiMessage aiMessage) {
            return "Assistant: " + aiMessage.text();
        }

        // Ignore other message types for now.
        return "";
    }
}
