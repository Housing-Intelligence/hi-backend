package com.meiocode.hihousing.ai.handler;

import com.meiocode.hihousing.ai.client.SemanticSearchClient;
import com.meiocode.hihousing.ai.dto.SemanticSearchRequest;
import com.meiocode.hihousing.ai.dto.SemanticSearchResponse;
import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.enums.RequestMode;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SemanticSearchHandler implements RequestHandler {

    private static final Logger log =
            LoggerFactory.getLogger(SemanticSearchHandler.class);

    private final SemanticSearchClient semanticSearchClient;

    public SemanticSearchHandler(
            SemanticSearchClient semanticSearchClient) {
        this.semanticSearchClient = semanticSearchClient;
    }

    @Override
    public RequestMode getSupportedMode() {
        return RequestMode.SEMANTIC_SEARCH;
    }

    @Override
    public String handle(
            String memoryId,
            String context,
            String message,
            RequestAnalysis analysis) {

        if (analysis.requiresClarification()) {
            log.info(
                    "Semantic search requires clarification. missingInformation={}",
                    analysis.missingInformation()
            );

            return buildClarificationMessage(analysis);
        }

        String query = message;

        Map<String, Object> filters = analysis.parameters();

        if (query == null || query.isBlank()) {
            return "What kind of community are you looking for?";
        }

        SemanticSearchRequest request =
                new SemanticSearchRequest(query, filters);

        log.info(
                "Executing semantic search. query={}, filters={}",
                query,
                filters
        );

        log.info("Analyzer parameters: {}", analysis.parameters());

        SemanticSearchResponse response =
                semanticSearchClient.search(request);

        log.info(
                "Semantic search completed. success={}",
                response.success()
        );

        if (!response.success()) {
            return "I couldn't complete the semantic search: "
                    + response.error();
        }

        return response.results().toString();
    }

    private String buildClarificationMessage(RequestAnalysis analysis) {

        if (analysis.missingInformation().contains("location")) {
            return "Which district or area in Beijing would you prefer?";
        }

        return "Could you provide a little more detail about the community you are looking for?";
    }
}
