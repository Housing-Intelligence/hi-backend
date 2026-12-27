package com.meiocode.hihousing.ai.client;

import org.springframework.stereotype.Component;

@Component
public class MockDataQueryClient implements DataQueryClient {

    @Override
    public String query(String instruction) {

        return """
                Mock Data Query Result

                Instruction:
                %s

                Data:
                - Community: Community A
                - District: Chaoyang
                - Average price: 65,000 CNY/sqm
                - Measurement period: Demo data
                - Source: Mock dataset

                Note: This is simulated data for development only.
                """.formatted(instruction);
    }
}