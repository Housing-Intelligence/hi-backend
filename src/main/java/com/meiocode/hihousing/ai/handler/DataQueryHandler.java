package com.meiocode.hihousing.ai.handler;

import com.meiocode.hihousing.ai.client.DataQueryClient;
import com.meiocode.hihousing.ai.dto.IntentInstruction;
import com.meiocode.hihousing.ai.dto.IntentResult;
import com.meiocode.hihousing.ai.enums.RequestMode;
import com.meiocode.hihousing.ai.router.RequestHandler;

import org.springframework.stereotype.Component;

@Component
public class DataQueryHandler implements RequestHandler {

    private final DataQueryClient dataQueryClient;

    public DataQueryHandler(DataQueryClient dataQueryClient) {
        this.dataQueryClient = dataQueryClient;
    }

    @Override
    public RequestMode getSupportedIntent() {
        return RequestMode.DATA_QUERY;
    }

    @Override
    public IntentResult handle(
            String memoryId,
            String context,
            String userMessage,
            IntentInstruction instruction) {

        String result = dataQueryClient.query(
                instruction.instruction());

        return new IntentResult(
                RequestMode.DATA_QUERY,
                result);
    }
}
