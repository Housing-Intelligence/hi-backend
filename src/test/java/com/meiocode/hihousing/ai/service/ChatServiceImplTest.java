package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.dto.ChatRequest;
import com.meiocode.hihousing.ai.dto.ChatResponse;
import com.meiocode.hihousing.conversation.repository.ConversationRepository;
import com.meiocode.hihousing.message.dto.CreateMessageRequest;
import com.meiocode.hihousing.message.dto.MessageResponse;
import com.meiocode.hihousing.message.entity.Message;
import com.meiocode.hihousing.message.entity.MessageRole;
import com.meiocode.hihousing.message.repository.MessageRepository;
import com.meiocode.hihousing.message.service.MessageService;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceImplTest {

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private MessageService messageService;

    @Mock
    private ChatMemoryProvider chatMemoryProvider;

    @Mock
    private ChatMemoryStore chatMemoryStore;

    @Mock
    private ChatMemory memory;

    @Mock
    private AiChat aiChat;

    private ChatServiceImpl chatService;

    private static final Long CONVERSATION_ID = 1001L;
    private static final String MEMORY_ID = "1001";

    @BeforeEach
    void setUp() {
        chatService = new ChatServiceImpl(
                conversationRepository,
                messageRepository,
                messageService,
                chatMemoryProvider,
                chatMemoryStore,
                aiChat
        );
    }

    @Test
    void shouldCompleteChatSuccessfullyWhenMemoryIsEmpty() {

        // Arrange
        when(conversationRepository.existsById(CONVERSATION_ID))
                .thenReturn(true);

        when(chatMemoryProvider.get(MEMORY_ID))
                .thenReturn(memory);

        when(memory.messages())
                .thenReturn(List.of());

        when(messageRepository
                .findTop9ByConversationIdOrderByCreatedAtDescIdDesc(
                        CONVERSATION_ID))
                .thenReturn(List.of());

        MessageResponse userResponse = new MessageResponse(
                1L,
                CONVERSATION_ID,
                MessageRole.USER,
                "Hello",
                Instant.now()
        );

        MessageResponse assistantResponse = new MessageResponse(
                2L,
                CONVERSATION_ID,
                MessageRole.ASSISTANT,
                "Hello! How can I help you?",
                Instant.now()
        );

        when(messageService.create(
                eq(CONVERSATION_ID),
                any(CreateMessageRequest.class)
        )).thenReturn(userResponse);

        when(aiChat.chat(MEMORY_ID, "Hello"))
                .thenReturn("Hello! How can I help you?");

        when(messageService.saveAssistantMessage(
                CONVERSATION_ID,
                "Hello! How can I help you?"
        )).thenReturn(assistantResponse);

        // Act
        ChatResponse response = chatService.chat(
                CONVERSATION_ID,
                new ChatRequest("Hello")
        );

        // Assert
        assertNotNull(response);
        assertEquals(CONVERSATION_ID, response.conversationId());
        assertEquals("Hello", response.userMessage().content());
        assertEquals(
                "Hello! How can I help you?",
                response.assistantMessage().content()
        );

        verify(messageService).create(
                eq(CONVERSATION_ID),
                any(CreateMessageRequest.class)
        );

        verify(aiChat).chat(MEMORY_ID, "Hello");

        verify(messageService).saveAssistantMessage(
                CONVERSATION_ID,
                "Hello! How can I help you?"
        );

        verify(chatMemoryStore, never()).deleteMessages(any());
    }

    @Test
    void shouldNotRestoreHistoryWhenRedisMemoryExists() {

        // Arrange
        when(conversationRepository.existsById(CONVERSATION_ID))
                .thenReturn(true);

        when(chatMemoryProvider.get(MEMORY_ID))
                .thenReturn(memory);

        when(memory.messages())
                .thenReturn(List.of(UserMessage.from("Previous message")));

        MessageResponse userResponse = new MessageResponse(
                1L,
                CONVERSATION_ID,
                MessageRole.USER,
                "How are you?",
                Instant.now()
        );

        MessageResponse assistantResponse = new MessageResponse(
                2L,
                CONVERSATION_ID,
                MessageRole.ASSISTANT,
                "I am fine.",
                Instant.now()
        );

        when(messageService.create(
                eq(CONVERSATION_ID),
                any(CreateMessageRequest.class)
        )).thenReturn(userResponse);

        when(aiChat.chat(MEMORY_ID, "How are you?"))
                .thenReturn("I am fine.");

        when(messageService.saveAssistantMessage(
                CONVERSATION_ID,
                "I am fine."
        )).thenReturn(assistantResponse);

        // Act
        ChatResponse response = chatService.chat(
                CONVERSATION_ID,
                new ChatRequest("How are you?")
        );

        // Assert
        assertNotNull(response);

        verify(messageRepository, never())
                .findTop9ByConversationIdOrderByCreatedAtDescIdDesc(
                        CONVERSATION_ID
                );

        verify(aiChat).chat(MEMORY_ID, "How are you?");
    }

    @Test
    void shouldRestoreHistoryFromDatabaseWhenRedisMemoryIsEmpty() {

        // Arrange
        when(conversationRepository.existsById(CONVERSATION_ID))
                .thenReturn(true);

        when(chatMemoryProvider.get(MEMORY_ID))
                .thenReturn(memory);

        when(memory.messages())
                .thenReturn(List.of());

        // Repository returns newest first
        Message newestMessage = mock(Message.class);
        when(newestMessage.getRole()).thenReturn(MessageRole.ASSISTANT);
        when(newestMessage.getContent()).thenReturn("Previous answer");

        Message oldestMessage = mock(Message.class);
        when(oldestMessage.getRole()).thenReturn(MessageRole.USER);
        when(oldestMessage.getContent()).thenReturn("Previous question");

        when(messageRepository
                .findTop9ByConversationIdOrderByCreatedAtDescIdDesc(
                        CONVERSATION_ID))
                .thenReturn(List.of(newestMessage, oldestMessage));

        MessageResponse userResponse = new MessageResponse(
                1L,
                CONVERSATION_ID,
                MessageRole.USER,
                "New question",
                Instant.now()
        );

        MessageResponse assistantResponse = new MessageResponse(
                2L,
                CONVERSATION_ID,
                MessageRole.ASSISTANT,
                "New answer",
                Instant.now()
        );

        when(messageService.create(
                eq(CONVERSATION_ID),
                any(CreateMessageRequest.class)
        )).thenReturn(userResponse);

        when(aiChat.chat(MEMORY_ID, "New question"))
                .thenReturn("New answer");

        when(messageService.saveAssistantMessage(
                CONVERSATION_ID,
                "New answer"
        )).thenReturn(assistantResponse);

        // Act
        chatService.chat(
                CONVERSATION_ID,
                new ChatRequest("New question")
        );

        // Assert: history must be restored chronologically
        InOrder inOrder = inOrder(memory);

        inOrder.verify(memory).add(any(UserMessage.class));
        inOrder.verify(memory).add(any(AiMessage.class));

        verify(messageRepository)
                .findTop9ByConversationIdOrderByCreatedAtDescIdDesc(
                        CONVERSATION_ID
                );
    }

    @Test
    void shouldInvalidateMemoryWhenAiCallFails() {

        // Arrange
        when(conversationRepository.existsById(CONVERSATION_ID))
                .thenReturn(true);

        when(chatMemoryProvider.get(MEMORY_ID))
                .thenReturn(memory);

        when(memory.messages())
                .thenReturn(List.of());

        when(messageRepository
                .findTop9ByConversationIdOrderByCreatedAtDescIdDesc(
                        CONVERSATION_ID))
                .thenReturn(List.of());

        when(messageService.create(
                eq(CONVERSATION_ID),
                any(CreateMessageRequest.class)
        )).thenReturn(new MessageResponse(
                1L,
                CONVERSATION_ID,
                MessageRole.USER,
                "Hello",
                Instant.now()
        ));

        when(aiChat.chat(MEMORY_ID, "Hello"))
                .thenThrow(new RuntimeException("AI service unavailable"));

        // Act
        assertThrows(
                RuntimeException.class,
                () -> chatService.chat(
                        CONVERSATION_ID,
                        new ChatRequest("Hello")
                )
        );

        // Assert
        verify(messageService).create(
                eq(CONVERSATION_ID),
                any(CreateMessageRequest.class)
        );

        verify(chatMemoryStore).deleteMessages(MEMORY_ID);

        verify(messageService, never())
                .saveAssistantMessage(anyLong(), anyString());
    }

    @Test
    void shouldInvalidateMemoryWhenAssistantMessageSaveFails() {

        // Arrange
        when(conversationRepository.existsById(CONVERSATION_ID))
                .thenReturn(true);

        when(chatMemoryProvider.get(MEMORY_ID))
                .thenReturn(memory);

        when(memory.messages())
                .thenReturn(List.of());

        when(messageRepository
                .findTop9ByConversationIdOrderByCreatedAtDescIdDesc(
                        CONVERSATION_ID))
                .thenReturn(List.of());

        when(messageService.create(
                eq(CONVERSATION_ID),
                any(CreateMessageRequest.class)
        )).thenReturn(new MessageResponse(
                1L,
                CONVERSATION_ID,
                MessageRole.USER,
                "Hello",
                Instant.now()
        ));

        when(aiChat.chat(MEMORY_ID, "Hello"))
                .thenReturn("Hello! How can I help you?");

        when(messageService.saveAssistantMessage(
                CONVERSATION_ID,
                "Hello! How can I help you?"
        )).thenThrow(new RuntimeException("Database save failed"));

        // Act
        assertThrows(
                RuntimeException.class,
                () -> chatService.chat(
                        CONVERSATION_ID,
                        new ChatRequest("Hello")
                )
        );

        // Assert
        verify(chatMemoryStore).deleteMessages(MEMORY_ID);
    }

    @Test
    void shouldThrowNotFoundWhenConversationDoesNotExist() {

        // Arrange
        when(conversationRepository.existsById(CONVERSATION_ID))
                .thenReturn(false);

        // Act
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatService.chat(
                        CONVERSATION_ID,
                        new ChatRequest("Hello")
                )
        );

        // Assert
        assertEquals(
                HttpStatus.NOT_FOUND,
                exception.getStatusCode()
        );

        verifyNoInteractions(
                chatMemoryProvider,
                messageService,
                aiChat
        );
    }
}
