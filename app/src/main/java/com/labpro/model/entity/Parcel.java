package com.labpro.model.entity;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Parcel {
    private final SimpleStringProperty id;
    private final SimpleStringProperty dimensi;
    private final SimpleIntegerProperty berat;
    private final SimpleStringProperty jenisBarang;
    private final SimpleStringProperty status;

    public Parcel(String id, String dimensi, int berat, String jenisBarang, String status) {
        this.id = new SimpleStringProperty(id);
        this.dimensi = new SimpleStringProperty(dimensi);
        this.berat = new SimpleIntegerProperty(berat);
        this.jenisBarang = new SimpleStringProperty(jenisBarang);
        this.status = new SimpleStringProperty(status);
    }

    // Properti JavaFX untuk setiap kolom
    public String getId() { return id.get(); }
    public SimpleStringProperty idProperty() { return id; }

    public String getDimensi() { return dimensi.get(); }
    public SimpleStringProperty dimensiProperty() { return dimensi; }

    public int getBerat() { return berat.get(); }
    public SimpleIntegerProperty beratProperty() { return berat; }

    public String getJenisBarang() { return jenisBarang.get(); }
    public SimpleStringProperty jenisBarangProperty() { return jenisBarang; }

    public String getStatus() { return status.get(); }
    public SimpleStringProperty statusProperty() { return status; }
}