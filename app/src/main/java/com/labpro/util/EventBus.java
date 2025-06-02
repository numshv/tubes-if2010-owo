package com.labpro.util;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class EventBus {

    private static EventBus instance = new EventBus();
    private Map<String, List<EventListener>> listeners;

    private EventBus() {
        // TODO: Implementasi konstruktor default
    }

    public static EventBus getInstance() {
        return instance;
    }

    public void subscribe(String eventType, EventListener listener) {
        // TODO: Implementasi metode ini
    }

    public void unsubscribe(String eventType, EventListener listener) {
        // TODO: Implementasi metode ini
    }

    public void post(String eventType, Object data) {
        // TODO: Implementasi metode ini
    }

    public CompletableFuture<Void> postAsync(String eventType, Object data) {
        // TODO: Implementasi metode ini
        return null;
    }
}
