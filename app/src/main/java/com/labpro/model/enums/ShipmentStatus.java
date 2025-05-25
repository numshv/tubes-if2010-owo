package com.labpro.model.enums;

public enum ShipmentStatus {

    WAITING_CONFIRMATION,
    PROCESSING,
    WAITING_COURIER,
    SHIPPED,
    ARRIVED,
    FAILED;

    public canTransitionTo(ShipmentStatus newStatus) {
        // TODO: Implementasi metode ini
        return null;
    }

    public isTerminalStatus() {
        // TODO: Implementasi metode ini
        return null;
    }
}
