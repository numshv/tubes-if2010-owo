package com.labpro.model.entity;

import java.time.LocalDateTime;
import java.util.List;

public abstract class Shipment implements Model {

    private String id;
    private String destination;
    private ShipmentType type;
    private ShipmentStatus status;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private String senderName;
    private String senderPhone;
    private String recipientName;
    private String recipientPhone;
    private List<Parcel> parcels;
    private Courier assignedCourier;
    private List<StatusLog> statusLogs;

    public getId() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getDestination() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getType() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getStatus() {
        // TODO: Implementasi metode ini
        return null;
    }

    public updateStatus(ShipmentStatus status, String message) {
        // TODO: Implementasi metode ini
        return null;
    }

    public addParcel(Parcel parcel) {
        // TODO: Implementasi metode ini
        return null;
    }

    public removeParcel(Parcel parcel) {
        // TODO: Implementasi metode ini
        return null;
    }

    public assignCourier(Courier courier) {
        // TODO: Implementasi metode ini
        return null;
    }

    public canTransitionTo(ShipmentStatus newStatus) {
        // TODO: Implementasi metode ini
        return null;
    }

    public validate() {
        // TODO: Implementasi metode ini
        return null;
    }
}
