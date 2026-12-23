package com.meiocode.hihousing.ai.service;

import com.meiocode.hihousing.ai.dto.IntentResult;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnswerGeneratorImpl implements AnswerGenerator {

    private final AnswerGeneratorAi answerGeneratorAi;

    public AnswerGeneratorImpl(
            AnswerGeneratorAi answerGeneratorAi
    ) {
        this.answerGeneratorAi = answerGeneratorAi;
    }

    @Override
    public String generate(
            String context,
            String history,
            String userMessage,
            List<IntentResult> results,
            List<String> missingInformation
    ) {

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
            return "No intent execution results are available.";
        }

        return results.stream()
                .map(result -> """
                        Intent: %s
                        Result:
                        %s
                        """.formatted(
                        result.intent(),
                        result.content()
                ))
                .collect(Collectors.joining("\n---\n"));
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
