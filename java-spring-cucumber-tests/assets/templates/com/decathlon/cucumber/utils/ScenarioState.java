package com.decathlon.cucumber.utils;

import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@ScenarioScope
@Component
public class ScenarioState {

    private final Map<String, Object> state = new HashMap<>();

    public void put(String key, Object value) {
        state.put(key, value);
    }

    public Object get(String key) {
        return state.get(key);
    }

    public Object getOrDefault(String key, Object defaultValue) {
        return state.getOrDefault(key, defaultValue);
    }

    public boolean contains(String key) {
        return state.containsKey(key);
    }

    public void clear() {
        state.clear();
    }
}
