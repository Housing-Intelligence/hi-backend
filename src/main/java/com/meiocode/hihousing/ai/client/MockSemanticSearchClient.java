package com.meiocode.hihousing.ai.client;

import org.springframework.stereotype.Component;

@Component
public class MockSemanticSearchClient
        implements SemanticSearchClient {

    @Override
    public String search(String instruction) {

        return """
                Mock Semantic Search Result

                Instruction:
                %s

                Matched Communities:

                1. Community A
                   District: Chaoyang
                   Green Score: 85
                   Noise Level: Low
                   Description: A relatively quiet residential area.

                2. Community B
                   District: Chaoyang
                   Green Score: 78
                   Noise Level: Low
                   Description: A residential area with nearby green spaces.

                Note: These are simulated records for development only.
                """.formatted(instruction);
    }
}
