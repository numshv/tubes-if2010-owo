package com.labpro.controller;

import com.labpro.service.notification.NotificationService;
import com.labpro.util.EventBus;

public abstract class BaseController {

    protected EventBus eventBus;
    protected NotificationService notificationService;

    public BaseController(EventBus eventBus, NotificationService notificationService) {
        this.eventBus = eventBus;
        this.notificationService = notificationService;
    }

    public void handleException(Exception e) {
        if (notificationService != null) {
            notificationService.sendNotification("Error: " + e.getMessage(), null); // Or to a specific admin user
        }
    }

    protected void publishEvent(String eventType, Object data) {
        if (eventBus != null) {
            eventBus.post(eventType, data);
        }
    }
}
