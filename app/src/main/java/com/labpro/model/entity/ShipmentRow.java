package com.labpro.model.entity;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class ShipmentRow {
    private final StringProperty noResi;
    private final StringProperty penerima;
    private final StringProperty alamat;
    private final StringProperty status;

    private final Shipment shipment;

    public ShipmentRow(Shipment shipment) {
        this.shipment = shipment;
        this.noResi = new SimpleStringProperty("INV" + shipment.getNoResi());
        this.penerima = new SimpleStringProperty(shipment.getRecipientName());
        this.alamat = new SimpleStringProperty(shipment.getDestination());
        this.status = new SimpleStringProperty(String.valueOf(shipment.getStatus()));
    }

    public Shipment getShipment() {
        return shipment;
    }

    public StringProperty noResiProperty() { return noResi; }
    public StringProperty penerimaProperty() { return penerima; }
    public StringProperty alamatProperty() { return alamat; }
    public StringProperty statusProperty() { return status; }
}