package com.labpro.model.entity;

import com.labpro.exception.ShipmentException;
import com.labpro.model.enums.ShipmentType;

public class DomesticShipment extends Shipment {

    private String provinceCode;
     public DomesticShipment() {
        super(); // Memanggil constructor default dari superclass (Shipment)
        this.setType(ShipmentType.DOMESTIC); // Pastikan tipe di-set
    }

    public DomesticShipment(String destination,
                        // ShipmentType type, // Tidak perlu parameter type, akan di-set internal
                        String senderName,
                        String senderPhone,
                        String recipientName,
                        String recipientPhone,
                        String provinceCode) throws ShipmentException {
        super(destination,
              senderName,
              senderPhone, recipientName, recipientPhone); // Panggil konstruktor super
        
        if (provinceCode == null || provinceCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Province code cannot be null or empty during DomesticShipment construction.");
        }
        this.provinceCode = provinceCode.trim();
        this.setType(ShipmentType.DOMESTIC); // Set type setelah super() dipanggil

        this.validate(); // Panggil validate di akhir konstruktor subclass
    }

    public String getProvinceCode() {
        return this.provinceCode;
    }

    public void setProvinceCode(String provinceCode) {
        if (provinceCode == null || provinceCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Province code cannot be set to null or empty.");
        }
        this.provinceCode = provinceCode.trim();
        this.updatedDate = java.time.LocalDateTime.now(); // Tandai sebagai pembaruan
    }

    public int calculateShippingCost() {
        // TODO: Implementasi metode ini berdasarkan provinceCode atau logika lainnya
        return -1; // Placeholder
    }

    @Override
    public void initializeObject() {
        // Baris ini SANGAT PENTING.
        // Ia memanggil implementasi metode dari kelas induknya, yaitu Shipment.java.
        super.initializeObject();

        // Anda bisa menambahkan logika inisialisasi khusus untuk DomesticShipment di sini jika ada.
    }


    @Override
    public void validate() throws ShipmentException {
        super.validate(); // Panggil validasi dari kelas Shipment (superclass)
        
        // Validasi spesifik untuk provinceCode
        if (this.provinceCode == null || this.provinceCode.trim().isEmpty()) { // Redundan jika sudah ada di constructor, tapi baik untuk konsistensi
            throw new ShipmentException("Province code cannot be null or empty.");
        }
        if (!this.provinceCode.matches("^[A-Z]{3}$")) { //
            throw new ShipmentException("Province code must be exactly 3 uppercase letters.");
        }
        // Pastikan type adalah DOMESTIC, seharusnya sudah di-set oleh constructor
        if (this.getType() != ShipmentType.DOMESTIC) {
            throw new ShipmentException("Shipment type for DomesticShipment must be DOMESTIC.");
        }
    }
}