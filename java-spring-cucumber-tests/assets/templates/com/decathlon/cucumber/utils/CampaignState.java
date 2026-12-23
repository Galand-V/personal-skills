package com.decathlon.cucumber.utils;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CampaignState {

    private final Map<String, Object> state = new ConcurrentHashMap<>();

    public void put(String key, Object value) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Campaign variable key must not be blank");
        }
        state.put(key, value);
    }

    public Object get(String key) {
        return state.get(key);
    }

    public boolean contains(String key) {
        return state.containsKey(Objects.requireNonNull(key, "Campaign variable key must not be null"));
    }

    public void clear() {
        state.clear();
    }
}
