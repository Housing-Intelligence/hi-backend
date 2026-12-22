
package com.meiocode.hihousing.ai.client;

import com.meiocode.hihousing.ai.dto.SemanticSearchRequest;
import com.meiocode.hihousing.ai.dto.SemanticSearchResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class MockSemanticSearchClient implements SemanticSearchClient {

    private static final Logger log = LoggerFactory.getLogger(MockSemanticSearchClient.class);

    private static final List<Map<String, Object>> MOCK_COMMUNITIES = List.of(
            Map.of(
                    "communityId", 101,
                    "communityName", "Mock Chaoyang Community",
                    "district", "朝阳区",
                    "greenScore", 90,
                    "noiseLevel", "LOW",
                    "description", "A quiet community with many green spaces."),
            Map.of(
                    "communityId", 102,
                    "communityName", "Mock Haidian Community",
                    "district", "海淀区",
                    "greenScore", 85,
                    "noiseLevel", "LOW",
                    "description", "A residential area with parks nearby."),
            Map.of(
                    "communityId", 103,
                    "communityName", "Mock Fengtai Community",
                    "district", "丰台区",
                    "greenScore", 70,
                    "noiseLevel", "MEDIUM",
                    "description", "A community with convenient facilities."),
            Map.of(
                    "communityId", 104,
                    "communityName", "Mock Chaoyang Community 2",
                    "district", "朝阳区",
                    "greenScore", 65,
                    "noiseLevel", "HIGH",
                    "description", "A community near busy roads."));

    @Override
    public SemanticSearchResponse search(SemanticSearchRequest request) {

        log.info("Mock semantic search filters: {}", request.filters());

        if (request.filters() != null) {
            log.info("District filter: {}", request.filters().get("district"));
            log.info("Environment filter: {}", request.filters().get("environment"));
        }

        if (request.query() == null || request.query().isBlank()) {
            return SemanticSearchResponse.failure(
                    "Search query cannot be empty.");
        }

        Map<String, Object> filters = request.filters();

        List<Map<String, Object>> results = MOCK_COMMUNITIES.stream()
                .filter(community -> matchesLocation(community, filters))
                .filter(community -> matchesEnvironment(community, filters))
                .toList();
                
        return SemanticSearchResponse.success(results);
    }

    private boolean matchesLocation(
            Map<String, Object> community,
            Map<String, Object> filters) {

        if (filters == null) {
            return true;
        }

        Object locationObject = filters.get("location");

        if (!(locationObject instanceof Map<?, ?> location)) {
            return true;
        }

        Object areasObject = location.get("areas");

        if (!(areasObject instanceof List<?> areas) || areas.isEmpty()) {
            return true;
        }

        Object district = community.get("district");

        return areas.contains(district);
    }

    private boolean matchesEnvironment(
            Map<String, Object> community,
            Map<String, Object> filters) {

        if (filters == null) {
            return true;
        }

        Object environmentObject = filters.get("environment");

        if (!(environmentObject instanceof Map<?, ?> environment)) {
            return true;
        }

        Object quiet = environment.get("quiet");

        if (!Boolean.TRUE.equals(quiet)) {
            return true;
        }

        return Objects.equals(community.get("noiseLevel"), "LOW");
    }
}
