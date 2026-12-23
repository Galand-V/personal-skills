package com.decathlon.cucumber.utils;

import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves {{VAR_NAME}} placeholders in request body strings and path variables.
 * Resolution order:
 * 1. ScenarioState — variables captured dynamically during the current test run
 *    (e.g., IDs returned by POST 201 responses stored with key "VAR_NAME_id")
 * 2. ApplicationProperties.variables — pre-configured IDs from application.properties
 *    (cucumber.variables.MY_VAR=value) or environment variables
 */
@Component
@ScenarioScope
public class VariableResolver {

    private static final Pattern PLACEHOLDER = Pattern.compile("\\{\\{([A-Za-z0-9_]+)\\}\\}");

    private final ScenarioState state;
    private final CampaignState campaignState;
    private final ApplicationProperties properties;

    public VariableResolver(ScenarioState state, CampaignState campaignState, ApplicationProperties properties) {
        this.state = state;
        this.campaignState = campaignState;
        this.properties = properties;
    }

    /**
     * Resolves all {{VAR}} placeholders in the given string value.
     * Returns the original value if null or blank.
     */
    public String resolve(String value) {
        if (value == null || value.isBlank()) {
            return value;
        }
        Matcher matcher = PLACEHOLDER.matcher(value);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String key = matcher.group(1);
            String resolved = resolveKey(key);
            matcher.appendReplacement(result, Matcher.quoteReplacement(resolved != null ? resolved : matcher.group(0)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Resolves a single key, checking ScenarioState first, then ApplicationProperties.variables.
     */
    public String resolveKey(String key) {
        Object fromState = state.get(key);
        if (fromState != null) {
            return String.valueOf(fromState);
        }
        Object fromCampaignState = campaignState.get(key);
        if (fromCampaignState != null) {
            return String.valueOf(fromCampaignState);
        }
        return properties.getVariables().get(key);
    }

    /**
     * Converts a resolved string to Long, returning null if blank or "null".
     */
    public Long resolveAsLong(String value) {
        String resolved = resolve(value);
        if (resolved == null || resolved.isBlank() || "null".equalsIgnoreCase(resolved)) {
            return null;
        }
        return Long.parseLong(resolved.trim());
    }

    /**
     * Converts a resolved string to Integer, returning null if blank or "null".
     */
    public Integer resolveAsInteger(String value) {
        String resolved = resolve(value);
        if (resolved == null || resolved.isBlank() || "null".equalsIgnoreCase(resolved)) {
            return null;
        }
        return Integer.parseInt(resolved.trim());
    }

    /**
     * Converts a resolved string to Float, returning null if blank or "null".
     */
    public Float resolveAsFloat(String value) {
        String resolved = resolve(value);
        if (resolved == null || resolved.isBlank() || "null".equalsIgnoreCase(resolved)) {
            return null;
        }
        return Float.parseFloat(resolved.trim());
    }

    /**
     * Converts a resolved string to Boolean, returning null if blank or "null".
     */
    public Boolean resolveAsBoolean(String value) {
        String resolved = resolve(value);
        if (resolved == null || resolved.isBlank() || "null".equalsIgnoreCase(resolved)) {
            return null;
        }
        return Boolean.parseBoolean(resolved.trim());
    }

    /**
     * Returns null for null/"null" strings. Blank strings are preserved as-is (e.g. "")
     * so that empty DataTable cell values are serialized as empty strings in the JSON
     * body instead of being silently dropped by @JsonInclude(NON_NULL).
     */
    public String resolveAsString(String value) {
        String resolved = resolve(value);
        if (resolved == null || "null".equalsIgnoreCase(resolved)) {
            return null;
        }
        return resolved;
    }
}
