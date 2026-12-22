package com.meiocode.hihousing.ai.handler;

import com.meiocode.hihousing.ai.client.DataQueryClient;
import com.meiocode.hihousing.ai.dto.DataQueryRequest;
import com.meiocode.hihousing.ai.dto.DataQueryResponse;
import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.enums.RequestMode;
import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class DataQueryHandler implements RequestHandler {

    private static final Logger log = LoggerFactory.getLogger(DataQueryHandler.class);
    private final DataQueryClient dataQueryClient;

    public DataQueryHandler(DataQueryClient dataQueryClient) {
        this.dataQueryClient = dataQueryClient;
    }

    @Override
    public RequestMode getSupportedMode() {
        return RequestMode.DATA_QUERY;
    }

    @Override
    public String handle(
            String memoryId,
            String context,
            String message,
            RequestAnalysis analysis) {

        // Step 1: Check whether clarification is required.
        if (analysis.requiresClarification() || isDistrictMissing(analysis)) {
            log.info(
                    "Data query requires clarification. missingInformation={}",
                    analysis.missingInformation());
            return buildClarificationMessage(analysis);
        }

        // Step 2: Build the data query request.
        DataQueryRequest request = new DataQueryRequest(
                analysis.intent(),
                analysis.parameters());

        log.info(
                "Executing data query. intent={}, parameters={}",
                analysis.intent(),
                analysis.parameters());

        log.info("Analyzer parameters: {}", analysis.parameters());
        log.info("Query district: {}", analysis.parameters().get("district"));

        // Step 3: Execute the query.
        DataQueryResponse response = dataQueryClient.query(request);

        log.info(
                "Data query completed. success={}",
                response.success());

        // Step 4: Handle query failure.
        if (!response.success()) {
            return "I couldn't retrieve the housing data: "
                    + response.error();
        }

        // Step 5: Return query results.
        return response.data().toString();
    }

    private boolean isDistrictMissing(RequestAnalysis analysis) {
        if (!"HOUSING_PRICE_TREND".equals(analysis.intent())) {
            return false;
        }

        if (analysis.parameters() == null) {
            return true;
        }

        Object district = analysis.parameters().get("district");

        return !(district instanceof String value) || value.isBlank();
    }

    private String buildClarificationMessage(RequestAnalysis analysis) {

        if (analysis.missingInformation().contains("district")) {
            return "Which district in Beijing would you like to check?";
        }

        return "I need a little more information before I can retrieve the housing data.";
    }
}