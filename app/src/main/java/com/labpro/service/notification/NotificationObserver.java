package com.labpro.service.notification;

import com.labpro.model.entity.Shipment; // Asumsi ada
import com.labpro.model.enums.ShipmentStatus; // Asumsi ada
import com.labpro.util.EventListener; // Asumsi ada

public class NotificationObserver implements StatusObserver, EventListener {

    private NotificationService notificationService;

    public NotificationObserver() {
        // TODO: Implementasi konstruktor default
    }

    public void onStatusChanged(Shipment shipment, ShipmentStatus oldStatus, ShipmentStatus newStatus) {
        // TODO: Implementasi metode ini
    }

    @Override
    public void handle(String eventType, Object data) {
        // TODO: Implementasi metode ini
    }
}
