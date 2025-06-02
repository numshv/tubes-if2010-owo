package com.labpro.controller;

import com.labpro.util.EventBus;
import com.labpro.service.notification.NotificationService;

public abstract class BaseController {

    protected EventBus eventBus;
    protected NotificationService notificationService;

    public void handleException(Exception e) {
        // TODO: Implementasi metode ini
    }

    protected void publishEvent(String eventType, Object data) {
        // TODO: Implementasi metode ini
    }
}
