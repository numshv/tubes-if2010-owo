package com.labpro.controller;

import com.labpro.model.user.User;
import com.labpro.service.notification.NotificationService;
import com.labpro.util.EventBus; // Diperlukan untuk parameter di sendNotification

public abstract class BaseController {

    protected EventBus eventBus;
    protected NotificationService notificationService;

    // Konstruktor default
    public BaseController() {
        // Inisialisasi dengan instance singleton atau biarkan null jika akan di-set kemudian
        this.eventBus = EventBus.getInstance(); // Asumsi EventBus adalah singleton
        this.notificationService = null; // Atau instance default jika ada
    }

    public BaseController(EventBus eventBus, NotificationService notificationService) {
        this.eventBus = eventBus;
        this.notificationService = notificationService;
    }

    // Setter untuk dependensi jika tidak diinjeksi melalui konstruktor
    public void setEventBus(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    public void setNotificationService(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    public void handleException(Exception e) {
        System.err.println("Controller Exception: " + e.getMessage()); // Logging dasar
        e.printStackTrace(); // Untuk debugging

        if (notificationService != null) {
            // Mengirim notifikasi ke pengguna admin atau null untuk notifikasi sistem
            notificationService.sendNotification("Terjadi kesalahan sistem: " + e.getMessage(), (User) null);
        }
        // Opsional: publikasikan event error
        publishEvent("SYSTEM_ERROR_OCCURRED", e.getClass().getSimpleName() + ": " + e.getMessage());
    }

    protected void publishEvent(String eventType, Object data) {
        if (eventBus != null) {
            eventBus.post(eventType, data);
        } else {
            System.err.println("EventBus tidak terinisialisasi. Tidak dapat mempublikasikan event: " + eventType);
        }
    }
}