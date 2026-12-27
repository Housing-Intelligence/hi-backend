package com.meiocode.hihousing.conversation.state.validation;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.Set;

@Component
public class ConversationStateValidator {

    private static final Set<String> CATEGORIES = Set.of(
            "location", "budget", "property",
            "commute", "environment", "facilities"
    );

    private static final Set<String> PROPERTY_TYPES = Set.of(
            "APARTMENT", "HOUSE", "STUDIO", "ROOM"
    );

    private static final Set<String> COMMUTE_MODES = Set.of(
            "BIKE", "WALK", "CAR", "PUBLIC_TRANSPORT"
    );

    public void validate(JsonNode searchCriteria) {
        if (searchCriteria == null || !searchCriteria.isObject()) {
            throw new IllegalArgumentException(
                    "Search criteria must be a JSON object"
            );
        }

        Iterator<String> categories = searchCriteria.fieldNames();

        while (categories.hasNext()) {
            String category = categories.next();

            if (!CATEGORIES.contains(category)) {
                throw new IllegalArgumentException(
                        "Unknown search criteria category: " + category
                );
            }

            JsonNode value = searchCriteria.get(category);

            if (value.isNull()) {
                continue;
            }

            if (!value.isObject()) {
                throw new IllegalArgumentException(
                        category + " must be a JSON object"
                );
            }

            switch (category) {
                case "location" -> validateLocation(value);
                case "budget" -> validateBudget(value);
                case "property" -> validateProperty(value);
                case "commute" -> validateCommute(value);
                case "environment" -> validateEnvironment(value);
                case "facilities" -> validateFacilities(value);
                default -> throw new IllegalArgumentException(
                        "Unsupported category: " + category
                );
            }
        }
    }

    private void validateLocation(JsonNode node) {
        checkFields(node, Set.of("city", "areas"));
        validateOptionalString(node, "city");
        validateOptionalStringArray(node, "areas");
    }

    private void validateBudget(JsonNode node) {
        checkFields(node, Set.of("min", "max", "currency", "period"));

        validateNonNegativeNumber(node, "min");
        validateNonNegativeNumber(node, "max");
        validateOptionalString(node, "currency");
        validateOptionalString(node, "period");

        JsonNode currency = node.get("currency");
        if (currency != null && !currency.isNull()
                && !currency.asText().matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(
                    "budget.currency must be a 3-letter uppercase code"
            );
        }

        JsonNode period = node.get("period");
        if (period != null && !period.isNull()
                && !"MONTHLY".equals(period.asText())) {
            throw new IllegalArgumentException(
                    "budget.period must be MONTHLY"
            );
        }

        JsonNode min = node.get("min");
        JsonNode max = node.get("max");

        if (min != null && !min.isNull()
                && max != null && !max.isNull()
                && min.asDouble() > max.asDouble()) {
            throw new IllegalArgumentException(
                    "budget.min cannot exceed budget.max"
            );
        }
    }

    private void validateProperty(JsonNode node) {
        checkFields(node, Set.of("types", "minBedrooms"));

        JsonNode types = node.get("types");
        if (types != null && !types.isNull()) {
            validateStringArray(types, "property.types");

            for (JsonNode type : types) {
                if (!PROPERTY_TYPES.contains(type.asText())) {
                    throw new IllegalArgumentException(
                            "Unsupported property type: " + type.asText()
                    );
                }
            }
        }

        JsonNode bedrooms = node.get("minBedrooms");
        if (bedrooms != null && !bedrooms.isNull()
                && (!bedrooms.isIntegralNumber() || bedrooms.asInt() < 0)) {
            throw new IllegalArgumentException(
                    "property.minBedrooms must be a non-negative integer"
            );
        }
    }

    private void validateCommute(JsonNode node) {
        checkFields(node, Set.of(
                "destination", "mode", "maxMinutes"
        ));

        validateOptionalString(node, "destination");

        JsonNode mode = node.get("mode");
        if (mode != null && !mode.isNull()
                && !COMMUTE_MODES.contains(mode.asText())) {
            throw new IllegalArgumentException(
                    "Unsupported commute mode: " + mode.asText()
            );
        }

        JsonNode maxMinutes = node.get("maxMinutes");
        if (maxMinutes != null && !maxMinutes.isNull()
                && (!maxMinutes.isIntegralNumber()
                || maxMinutes.asInt() <= 0)) {
            throw new IllegalArgumentException(
                    "commute.maxMinutes must be a positive integer"
            );
        }
    }

    private void validateEnvironment(JsonNode node) {
        checkFields(node, Set.of("quiet", "green"));
        validateOptionalBoolean(node, "quiet");
        validateOptionalBoolean(node, "green");
    }

    private void validateFacilities(JsonNode node) {
        checkFields(node, Set.of("preferredFacilities"));
        validateOptionalStringArray(node, "preferredFacilities");
    }

    private void checkFields(JsonNode node, Set<String> allowedFields) {
        Iterator<String> fields = node.fieldNames();

        while (fields.hasNext()) {
            String field = fields.next();

            if (!allowedFields.contains(field)) {
                throw new IllegalArgumentException(
                        "Unknown field: " + field
                );
            }
        }
    }

    private void validateOptionalString(JsonNode node, String field) {
        JsonNode value = node.get(field);

        if (value != null && !value.isNull() && !value.isTextual()) {
            throw new IllegalArgumentException(
                    field + " must be a string"
            );
        }
    }

    private void validateOptionalBoolean(JsonNode node, String field) {
        JsonNode value = node.get(field);

        if (value != null && !value.isNull() && !value.isBoolean()) {
            throw new IllegalArgumentException(
                    field + " must be a boolean"
            );
        }
    }

    private void validateNonNegativeNumber(JsonNode node, String field) {
        JsonNode value = node.get(field);

        if (value != null && !value.isNull()
                && (!value.isNumber() || value.asDouble() < 0)) {
            throw new IllegalArgumentException(
                    field + " must be a non-negative number"
            );
        }
    }

    private void validateOptionalStringArray(
            JsonNode node,
            String field
    ) {
        JsonNode value = node.get(field);

        if (value != null && !value.isNull()) {
            validateStringArray(value, field);
        }
    }

    private void validateStringArray(JsonNode value, String field) {
        if (!value.isArray()) {
            throw new IllegalArgumentException(
                    field + " must be an array"
            );
        }

        for (JsonNode item : value) {
            if (!item.isTextual() || item.asText().isBlank()) {
                throw new IllegalArgumentException(
                        field + " must contain non-empty strings"
                );
            }
        }
    }
}