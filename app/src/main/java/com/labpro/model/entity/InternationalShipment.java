package com.labpro.model.entity;

import com.labpro.exception.ShipmentException; // Diperlukan untuk validate()
import com.labpro.model.enums.ShipmentType; // Diperlukan untuk konstruktor super

public class InternationalShipment extends Shipment {

    private String countryCode;
    private boolean customsCleared;
    private CustomsInformation customsInformation; // Opsional, bisa null
     public InternationalShipment() {
        super(); // Memanggil constructor default dari superclass (Shipment)
        this.setType(ShipmentType.INTERNATIONAL); // Pastikan tipe di-set
    }

    public InternationalShipment(String destination,
                                 String senderName,
                                 String senderPhone,
                                 String recipientName,
                                 String recipientPhone,
                                 String countryCode) throws ShipmentException {
        super(destination, senderName, senderPhone, recipientName, recipientPhone); // Panggil konstruktor super
        
        if (countryCode == null || countryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Country code cannot be null or empty during InternationalShipment construction.");
        }
        this.countryCode = countryCode.trim();
        this.setType(ShipmentType.INTERNATIONAL); // Set type setelah super() dipanggil
        this.customsCleared = false; // Default
        // this.customsInformation bisa di-set terpisah melalui setter jika diperlukan
        
        this.validate(); // Panggil validate di akhir konstruktor subclass
    }

    public String getCountryCode() {
        return this.countryCode;
    }

    @Override
    public void initializeObject() {
        // Baris ini SANGAT PENTING.
        // Ia memanggil implementasi metode dari kelas induknya, yaitu Shipment.java.
        super.initializeObject();

        // Anda bisa menambahkan logika inisialisasi khusus untuk DomesticShipment di sini jika ada.
    }


    public void setCountryCode(String countryCode) {
        if (countryCode == null || countryCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Country code cannot be set to null or empty.");
        }
        this.countryCode = countryCode.trim();
        this.updatedDate = java.time.LocalDateTime.now();
    }

    public boolean isCustomsCleared() {
        return this.customsCleared;
    }

    public void setCustomsCleared(boolean cleared) {
        this.customsCleared = cleared;
        this.updatedDate = java.time.LocalDateTime.now();
    }

    public CustomsInformation getCustomsInformation() {
        return this.customsInformation;
    }

    public void setCustomsInformation(CustomsInformation customsInformation) {
        // customsInformation boleh null, tapi jika tidak null, sebaiknya divalidasi
        if (customsInformation != null) {
            try {
                customsInformation.validate();
            } catch (com.labpro.exception.ValidationException e) { // Tangkap exception yang sesuai
                throw new IllegalArgumentException("Invalid customs information: " + e.getMessage(), e);
            }
        }
        this.customsInformation = customsInformation;
        this.updatedDate = java.time.LocalDateTime.now();
    }

    public double calculateShippingCost() {
        // TODO: Implementasi metode ini berdasarkan countryCode, customs, dll.
        return 0.0; // Placeholder
    }

    @Override
    public void validate() throws ShipmentException {
        super.validate(); // Panggil validasi dari kelas Shipment (superclass)
        
        // Validasi spesifik untuk countryCode
        if (countryCode == null || countryCode.trim().isEmpty()) { // Redundan jika sudah ada di constructor
            throw new ShipmentException("Country code cannot be empty");
        }
        if (!countryCode.matches("[A-Z]{2}")) { //
            throw new ShipmentException("Invalid country code format. Must be 2 uppercase letters (ISO format)");
        }

        // Validasi customsInformation jika tidak null
        if (customsInformation != null) {
            try {
                customsInformation.validate();
            } catch (com.labpro.exception.ValidationException e) { // Tangkap exception yang sesuai
                throw new ShipmentException("Customs information is invalid: " + e.getUserMessage(), e);
            }
        }
        
        // Pastikan type adalah INTERNATIONAL, seharusnya sudah di-set oleh constructor
        if (this.getType() != ShipmentType.INTERNATIONAL) {
            throw new ShipmentException("Shipment type for InternationalShipment must be INTERNATIONAL.");
        }
    }
}