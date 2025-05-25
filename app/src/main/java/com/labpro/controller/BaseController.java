package com.labpro.controller;

public abstract class BaseController {

    protected EventBus eventBus;
    protected NotificationService notificationService;

    public handleException(Exception e) {
        // TODO: Implementasi metode ini
        return null;
    }

    protected publishEvent(String eventType, Object data) {
        // TODO: Implementasi metode ini
        return null;
    }
}
