package com.meiocode.hihousing.ai.handler;

import com.meiocode.hihousing.ai.client.SemanticSearchClient;
import com.meiocode.hihousing.ai.dto.IntentInstruction;
import com.meiocode.hihousing.ai.dto.IntentResult;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.router.RequestHandler;

import org.springframework.stereotype.Component;

@Component
public class SemanticSearchHandler implements RequestHandler {

    private final SemanticSearchClient semanticSearchClient;

    public SemanticSearchHandler(
            SemanticSearchClient semanticSearchClient) {
        this.semanticSearchClient = semanticSearchClient;
    }

    @Override
    public RequestMode getSupportedIntent() {
        return RequestMode.SEMANTIC_SEARCH;
    }

    @Override
    public IntentResult handle(
            String memoryId,
            String context,
            String userMessage,
            IntentInstruction instruction) {

        String result = semanticSearchClient.search(
                instruction.instruction());

        return new IntentResult(
                RequestMode.SEMANTIC_SEARCH,
                result);
    }
}
