package com.labpro.model.entity;

import com.labpro.exception.ShipmentException; // Diperlukan untuk validate()
import com.labpro.model.enums.ShipmentType; // Diperlukan untuk konstruktor super

public class InternationalShipment extends Shipment {

    private String countryCode;
    private boolean customsCleared;
    private CustomsInformation customsInformation;

    // Konstruktor yang mungkin diperlukan berdasarkan diagram dan kelas induk
    public InternationalShipment(String destination,
                                 String senderName,
                                 String senderPhone,
                                 String recipientName,
                                 String recipientPhone,
                                 String countryCode) throws ShipmentException {
        super(destination, senderName, senderPhone, recipientName, recipientPhone);
        this.type = ShipmentType.INTERNATIONAL;
        this.countryCode = countryCode;
        this.customsCleared = false; // Default
        validate(); // Panggil validasi spesifik jika ada
    }


    public String getCountryCode() {
        // TODO: Implementasi metode ini
        return this.countryCode;
    }

    public boolean isCustomsCleared() {
        // TODO: Implementasi metode ini
        return this.customsCleared;
    }

    public void setCustomsCleared(boolean cleared) {
        // TODO: Implementasi metode ini
        this.customsCleared = cleared;
    }

    public double calculateShippingCost() {
        // TODO: Implementasi metode ini
        return 0.0;
    }

    @Override
    public void validate() throws ShipmentException {
        super.validate();
        if (countryCode == null || countryCode.trim().isEmpty()) {
            throw new ShipmentException("Country code cannot be empty");
        }
        
        if (!countryCode.matches("[A-Z]{2}")) {
            throw new ShipmentException("Invalid country code format. Must be 2 uppercase letters (ISO format)");
        }
    }
}
