package com.labpro.service.notification;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import com.labpro.model.user.User;
import com.labpro.service.threading.ThreadManager;

public class NotificationService {

    private ThreadManager threadManager;
    private List<NotificationListener> listeners;

    public NotificationService() {
        // TODO: Implementasi konstruktor default
    }

    public void addListener(NotificationListener listener) {
        // TODO: Implementasi metode ini
    }

    public void removeListener(NotificationListener listener) {
        // TODO: Implementasi metode ini
    }

    public void sendNotification(String message, User user) {
        // TODO: Implementasi metode ini
    }

    public CompletableFuture<Void> sendNotificationAsync(String message, User user) {
        // TODO: Implementasi metode ini
        return null;
    }
}
