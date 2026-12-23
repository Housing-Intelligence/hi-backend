package com.meiocode.hihousing.ai.router;

import com.meiocode.hihousing.ai.dto.RequestAnalysis;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.handler.RequestHandler;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class IntentRouter {

    private final Map<RequestMode, RequestHandler> handlers;

    public IntentRouter(List<RequestHandler> requestHandlers) {

        Map<RequestMode, RequestHandler> handlerMap =
                new EnumMap<>(RequestMode.class);

        for (RequestHandler handler : requestHandlers) {

            RequestMode mode = handler.getSupportedMode();

            RequestHandler existing = handlerMap.putIfAbsent(mode, handler);

            if (existing != null) {
                throw new IllegalStateException(
                        "Multiple handlers registered for RequestMode: " + mode
                );
            }
        }

        this.handlers = Map.copyOf(handlerMap);
    }

    /**
     * Routes the analyzed request to its corresponding handler.
     */
    public String route(
            String memoryId,
            String context,
            String message,
            RequestAnalysis analysis) {

        RequestMode requestMode = analysis.requestMode();

        RequestHandler handler = handlers.get(requestMode);

        if (handler == null) {
            throw new IllegalArgumentException(
                    "No handler registered for RequestMode: " + requestMode
            );
        }

        return handler.handle(
                memoryId,
                context,
                message,
                analysis
        );
    }
}
