package com.meiocode.hihousing.ai.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.service.AiServices;
import lombok.RequiredArgsConstructor;
import com.meiocode.hihousing.ai.analyzer.RequestAnalyzer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.meiocode.hihousing.ai.service.AnswerGeneratorAi;
import com.meiocode.hihousing.ai.service.ConversationAi;
import com.meiocode.hihousing.ai.tool.TimeTool;

@Configuration
@RequiredArgsConstructor
public class AiChatConfiguration {

    private final ChatModel chatModel;

    @Bean
    public RequestAnalyzer requestAnalyzer() {
        return AiServices.builder(RequestAnalyzer.class)
                .chatModel(chatModel)
                .build();
    }

    @Bean
    public AnswerGeneratorAi answerGeneratorAi() {
        return AiServices.builder(AnswerGeneratorAi.class)
                .chatModel(chatModel)
                .tools(new TimeTool())
                .build();
    }

    @Bean
    public ConversationAi conversationAi() {
        return AiServices.builder(ConversationAi.class)
                .chatModel(chatModel)
                .build();
    }

}
