package com.labpro.model.entity;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

// Kelas sederhana ini HANYA untuk menampung data yang akan ditampilkan di tabel UI.
public class ShipmentRow {
    private final String shipmentId; 
    private final StringProperty noResi;
    private final StringProperty penerima;
    private final StringProperty alamat;
    private final StringProperty status;

    public ShipmentRow(String shipmentId, String noResi, String penerima, String alamat, String status) {
        this.shipmentId = shipmentId; // <-- TAMBAHKAN BARIS INI
        this.noResi = new SimpleStringProperty(noResi);
        this.penerima = new SimpleStringProperty(penerima);
        this.alamat = new SimpleStringProperty(alamat);
        this.status = new SimpleStringProperty(status);
    }

    public String getShipmentId() {
        return shipmentId;
    }

    public String getStatus() {
        return this.status.get();
    }
    // Properti ini akan digunakan oleh TableView untuk menampilkan data.
    public StringProperty noResiProperty() { return noResi; }
    public StringProperty penerimaProperty() { return penerima; }
    public StringProperty alamatProperty() { return alamat; }
    public StringProperty statusProperty() { return status; }
}