//package com.labpro.model.entity;
//
//import com.labpro.exception.ShipmentException; // Diperlukan untuk validate()
//import com.labpro.model.enums.ShipmentType; // Diperlukan untuk konstruktor super
//
//public class InternationalShipment extends Shipment {
//
//    private String countryCode;
//    private boolean customsCleared;
//
//    public InternationalShipment() {
//        // TODO: Implementasi konstruktor default
//        // Contoh: super("Default Dest", ShipmentType.INTERNATIONAL, "Sender", "Phone", "Recipient", "Phone");
//    }
//
//    // Konstruktor yang mungkin diperlukan berdasarkan diagram dan kelas induk
//    public InternationalShipment(String destination,
//                                 ShipmentType type,
//                                 String senderName,
//                                 String senderPhone,
//                                 String recipientName,
//                                 String recipientPhone,
//                                 String countryCode) throws ShipmentException {
//        super(destination, type, senderName, senderPhone, recipientName, recipientPhone);
//        this.countryCode = countryCode;
//        this.customsCleared = false; // Default
//        validate(); // Panggil validasi spesifik jika ada
//    }
//
//
//    public String getCountryCode() {
//        // TODO: Implementasi metode ini
//        return this.countryCode;
//    }
//
//    public boolean isCustomsCleared() {
//        // TODO: Implementasi metode ini
//        return this.customsCleared;
//    }
//
//    public void setCustomsCleared(boolean cleared) {
//        // TODO: Implementasi metode ini
//        this.customsCleared = cleared;
//    }
//
//    public double calculateShippingCost() {
//        // TODO: Implementasi metode ini
//        return 0.0;
//    }
//
//    @Override
//    public void validate() throws ShipmentException {
//        // TODO: Implementasi metode ini
//    }
//}
