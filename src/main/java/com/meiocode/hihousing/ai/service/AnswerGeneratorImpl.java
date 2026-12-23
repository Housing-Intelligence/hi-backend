package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.dto.IntentResult;
import com.meiocode.hihousing.ai.enums.RequestMode;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnswerGeneratorImpl implements AnswerGenerator {

    private final AnswerGeneratorAi answerGeneratorAi;

    public AnswerGeneratorImpl(AnswerGeneratorAi answerGeneratorAi) {
        this.answerGeneratorAi = answerGeneratorAi;
    }

    @Override
    public String generate(
            String context,
            String history,
            String userMessage,
            List<IntentResult> results,
            List<String> missingInformation) {

        String resultContent = formatResults(results);

        String missingInfoContent = missingInformation == null
                ? ""
                : String.join("\n", missingInformation);

        return answerGeneratorAi.generate(
                nullToEmpty(context),
                nullToEmpty(history),
                nullToEmpty(userMessage),
                resultContent,
                missingInfoContent
        );
    }

    private String formatResults(List<IntentResult> results) {

        if (results == null || results.isEmpty()) {
            return "No intent outputs are available.";
        }

        return results.stream()
                .map(this::formatResult)
                .collect(Collectors.joining("\n\n---\n\n"));
    }

    private String formatResult(IntentResult result) {

        if (result.intent() == RequestMode.CONVERSATION) {
            return """
                    Independent Conversation Task:
                    %s

                    This is a task instruction, not an external business result.
                    """.formatted(result.content());
        }

        return """
                Intent: %s
                Business Service Result:
                %s
                """.formatted(
                result.intent(),
                result.content()
        );
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
