package com.meiocode.hihousing.ai.dto;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.Collections;

public record RequestAnalysis(
        List<IntentInstruction> intents,
        Map<String, Object> stateUpdates,
        boolean requiresClarification,
        List<String> missingInformation
) {
    public RequestAnalysis {
        intents = intents == null
                ? List.of()
                : List.copyOf(intents);

        stateUpdates = stateUpdates == null
                ? Map.of()
                : Collections.unmodifiableMap(
                        new LinkedHashMap<>(stateUpdates));

        missingInformation = missingInformation == null
                ? List.of()
                : List.copyOf(missingInformation);
    }
}
