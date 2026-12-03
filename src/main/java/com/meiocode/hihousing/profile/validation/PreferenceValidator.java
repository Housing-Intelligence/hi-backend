package com.meiocode.hihousing.profile.validation;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@Component
public class PreferenceValidator {

    private static final Map<String, Set<String>> ALLOWED_FIELDS = Map.of(
            "budget", Set.of("min", "max", "currency", "period"),
            "location", Set.of("preferredCities", "preferredAreas"),
            "property", Set.of("types", "minBedrooms"),
            "commute", Set.of("destination", "mode", "maxMinutes"),
            "environment", Set.of("quiet", "green"),
            "facilities", Set.of("preferredFacilities"));

    private static final Set<String> PROPERTY_TYPES = Set.of(
            "APARTMENT",
            "HOUSE",
            "STUDIO",
            "ROOM");

    private static final Set<String> COMMUTE_MODES = Set.of(
            "BIKE",
            "WALK",
            "CAR",
            "PUBLIC_TRANSPORT");

    private static final Set<String> BUDGET_PERIODS = Set.of(
            "MONTHLY");

    public void validate(JsonNode preferences) {
        if (preferences == null || !preferences.isObject()) {
            reject("Preferences must be a JSON object");
        }

        Iterator<Map.Entry<String, JsonNode>> categories = preferences.properties().iterator();

        while (categories.hasNext()) {
            Map.Entry<String, JsonNode> category = categories.next();

            String categoryName = category.getKey();
            JsonNode categoryValue = category.getValue();

            if (!ALLOWED_FIELDS.containsKey(categoryName)) {
                reject("Unknown preference category: " + categoryName);
            }

            // Allow null to clear an entire category
            if (categoryValue.isNull()) {
                continue;
            }

            if (!categoryValue.isObject()) {
                reject(categoryName + " must be a JSON object");
            }

            Iterator<Map.Entry<String, JsonNode>> fields = categoryValue.properties().iterator();

            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();

                String fieldName = field.getKey();
                JsonNode value = field.getValue();

                if (!ALLOWED_FIELDS.get(categoryName).contains(fieldName)) {
                    reject("Unknown field: " + categoryName + "." + fieldName);
                }

                validateField(categoryName, fieldName, value);
            }
        }

        validateBudgetRange(preferences);
    }

    private void validateField(
            String category,
            String field,
            JsonNode value) {
        // Explicit null means clear this field.
        if (value.isNull()) {
            return;
        }

        switch (category + "." + field) {

            case "budget.min", "budget.max" ->
                requireNonNegativeNumber(value, category, field);

            case "budget.currency" ->
                requireCurrency(value);

            case "budget.period" ->
                requireAllowedValue(value, BUDGET_PERIODS,
                        category, field);

            case "location.preferredCities",
                    "location.preferredAreas",
                    "facilities.preferredFacilities" ->
                requireStringArray(value, category, field);

            case "property.types" ->
                requireAllowedArray(value, PROPERTY_TYPES,
                        category, field);

            case "property.minBedrooms" ->
                requireNonNegativeInteger(value, category, field);

            case "commute.destination" ->
                requireText(value, category, field);

            case "commute.mode" ->
                requireAllowedValue(value, COMMUTE_MODES,
                        category, field);

            case "commute.maxMinutes" ->
                requirePositiveInteger(value, category, field);

            case "environment.quiet",
                    "environment.green" ->
                requireBoolean(value, category, field);

            default ->
                reject("Unsupported field: " + category + "." + field);
        }
    }

    private void requireNonNegativeNumber(
            JsonNode value,
            String category,
            String field) {
        if (!value.isNumber() || !Double.isFinite(value.doubleValue())
                || value.doubleValue() < 0) {
            reject(category + "." + field
                    + " must be a non-negative number");
        }
    }

    private void requireNonNegativeInteger(
            JsonNode value,
            String category,
            String field) {
        if (!value.isIntegralNumber() || value.longValue() < 0) {
            reject(category + "." + field
                    + " must be a non-negative integer");
        }
    }

    private void requirePositiveInteger(
            JsonNode value,
            String category,
            String field) {
        if (!value.isIntegralNumber() || value.longValue() <= 0) {
            reject(category + "." + field
                    + " must be a positive integer");
        }
    }

    private void requireText(
            JsonNode value,
            String category,
            String field) {
        if (!value.isTextual() || value.asText().isBlank()) {
            reject(category + "." + field
                    + " must be a non-empty string");
        }
    }

    private void requireCurrency(JsonNode value) {
        if (!value.isTextual()
                || !value.asText().matches("[A-Z]{3}")) {
            reject("budget.currency must be a 3-letter uppercase currency code");
        }
    }

    private void requireStringArray(
            JsonNode value,
            String category,
            String field) {
        if (!value.isArray()) {
            reject(category + "." + field + " must be an array");
        }

        for (JsonNode item : value) {
            if (!item.isTextual() || item.asText().isBlank()) {
                reject(category + "." + field
                        + " must contain only non-empty strings");
            }
        }
    }

    private void requireAllowedArray(
            JsonNode value,
            Set<String> allowedValues,
            String category,
            String field) {
        requireStringArray(value, category, field);

        for (JsonNode item : value) {
            if (!allowedValues.contains(item.asText())) {
                reject("Unsupported value in "
                        + category + "." + field + ": " + item.asText());
            }
        }
    }

    private void requireAllowedValue(
            JsonNode value,
            Set<String> allowedValues,
            String category,
            String field) {
        requireText(value, category, field);

        if (!allowedValues.contains(value.asText())) {
            reject("Unsupported value for "
                    + category + "." + field + ": " + value.asText());
        }
    }

    private void requireBoolean(
            JsonNode value,
            String category,
            String field) {
        if (!value.isBoolean()) {
            reject(category + "." + field + " must be a boolean");
        }
    }

    private void validateBudgetRange(JsonNode preferences) {
        JsonNode budget = preferences.get("budget");

        if (budget == null || !budget.isObject()) {
            return;
        }

        JsonNode min = budget.get("min");
        JsonNode max = budget.get("max");

        if (min == null || max == null
                || min.isNull() || max.isNull()) {
            return;
        }

        if (min.doubleValue() > max.doubleValue()) {
            reject("budget.min must not be greater than budget.max");
        }
    }

    private void reject(String message) {
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message);
    }
}
