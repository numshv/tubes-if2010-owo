package com.labpro.model.entity;

import com.labpro.model.enums.ParcelStatus;

public class Parcel implements Model {

    private String id;
    private Dimension3D dimensions;
    private double weight;
    private String itemType;
    private ParcelStatus status;
    private Shipment associatedShipment;

    public Parcel() {
        // TODO: Implementasi konstruktor default
    }

    public getId() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getDimensions() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getWeight() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getItemType() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getStatus() {
        // TODO: Implementasi metode ini
        return null;
    }

    public updateStatus(ParcelStatus status) {
        // TODO: Implementasi metode ini
        return null;
    }

    public isAssigned() {
        // TODO: Implementasi metode ini
        return null;
    }

    public validate() {
        // TODO: Implementasi metode ini
        return null;
    }
}
