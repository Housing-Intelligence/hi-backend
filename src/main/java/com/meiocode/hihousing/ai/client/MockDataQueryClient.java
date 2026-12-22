package com.meiocode.hihousing.ai.client;

import com.meiocode.hihousing.ai.dto.DataQueryRequest;
import com.meiocode.hihousing.ai.dto.DataQueryResponse;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class MockDataQueryClient implements DataQueryClient {

        private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MockDataQueryClient.class);

    @Override
    public DataQueryResponse query(DataQueryRequest request) {

        log.info("Mock query parameters: {}", request.parameters());

        return switch (request.intent()) {
            case "HOUSING_PRICE_TREND" -> getHousingPriceTrend(request);
            default -> DataQueryResponse.failure(
                    "Unsupported data query intent: " + request.intent()
            );
        };
    }

    private DataQueryResponse getHousingPriceTrend(
            DataQueryRequest request) {

        String district = (String) request.parameters().get("district");

        if (district == null || district.isBlank()) {
            return DataQueryResponse.failure(
                    "Missing required parameter: district"
            );
        }

        Map<String, Object> data = Map.of(
                "district", district,
                "currency", "CNY",
                "unit", "CNY/sqm",
                "trend", List.of(
                        Map.of(
                                "month", "2025-01",
                                "averagePrice", 52000
                        ),
                        Map.of(
                                "month", "2025-02",
                                "averagePrice", 51500
                        ),
                        Map.of(
                                "month", "2025-03",
                                "averagePrice", 50800
                        ),
                        Map.of(
                                "month", "2025-04",
                                "averagePrice", 51200
                        )
                )
        );

        return DataQueryResponse.success(data);
    }
}