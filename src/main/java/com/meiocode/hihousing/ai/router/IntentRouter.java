package com.meiocode.hihousing.ai.router;

import com.meiocode.hihousing.ai.dto.IntentInstruction;
import com.meiocode.hihousing.ai.dto.IntentResult;
import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.enums.RequestMode;

import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Component
public class IntentRouter {

    private final Map<RequestMode, RequestHandler> handlers =
            new EnumMap<>(RequestMode.class);

    public IntentRouter(List<RequestHandler> requestHandlers) {

        for (RequestHandler handler : requestHandlers) {

            RequestHandler existing = handlers.put(
                    handler.getSupportedIntent(),
                    handler);

            if (existing != null) {
                throw new IllegalStateException(
                        "Duplicate handler for intent: "
                                + handler.getSupportedIntent());
            }
        }

        for (RequestMode mode : RequestMode.values()) {
            if (!handlers.containsKey(mode)) {
                throw new IllegalStateException(
                        "Missing handler for intent: " + mode);
            }
        }
    }

    public List<IntentResult> route(
            String memoryId,
            String context,
            String userMessage,
            RequestAnalysis analysis) {

        List<IntentResult> results = new ArrayList<>();

        for (IntentInstruction instruction : analysis.intents()) {

            RequestHandler handler = handlers.get(
                    instruction.intent());

            if (handler == null) {
                throw new IllegalArgumentException(
                        "Unsupported intent: " + instruction.intent());
            }

            IntentResult result = handler.handle(
                    memoryId,
                    context,
                    userMessage,
                    instruction);

            results.add(result);
        }

        return List.copyOf(results);
    }
}
