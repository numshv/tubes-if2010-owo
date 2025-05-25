package com.labpro.util;

import java.util.List;
import java.util.Map;

public class EventBus {

    private static EventBus instance;
    private Map<String, List<EventListener>> listeners;

    public EventBus() {
        // TODO: Implementasi konstruktor default
    }

    public getInstance() {
        // TODO: Implementasi metode ini
        return null;
    }

    public subscribe(String eventType, EventListener listener) {
        // TODO: Implementasi metode ini
        return null;
    }

    public unsubscribe(String eventType, EventListener listener) {
        // TODO: Implementasi metode ini
        return null;
    }

    public post(String eventType, Object data) {
        // TODO: Implementasi metode ini
        return null;
    }

    public postAsync(String eventType, Object data) {
        // TODO: Implementasi metode ini
        return null;
    }
}
