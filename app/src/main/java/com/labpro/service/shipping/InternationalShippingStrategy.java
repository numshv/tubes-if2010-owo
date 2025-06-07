package com.labpro.service.shipping;

import com.labpro.model.entity.CustomsInformation; //
import com.labpro.model.entity.InternationalShipment; //
import com.labpro.model.entity.Parcel; //
import com.labpro.model.entity.Shipment; //

public class InternationalShippingStrategy implements ShippingCostStrategy {

    private static final String STRATEGY_NAME = "INTERNATIONAL_SHIPPING";
    private static final double BASE_COST_PER_KG_INTERNATIONAL = 25000; // Biaya dasar internasional per kg
    private static final double CUSTOMS_PROCESSING_FEE_BASE = 50000; // Biaya proses pabean dasar
    private static final double INSURANCE_RATE = 0.02; // 2% dari nilai barang (contoh, jika nilai barang ada)

    public InternationalShippingStrategy() {
        // Konstruktor default
    }

    @Override
    public double calculateCost(Shipment shipment) {
        if (!(shipment instanceof InternationalShipment)) { //
            System.err.println("InternationalShippingStrategy hanya dapat menghitung biaya untuk InternationalShipment.");
            return 0.0;
        }

        InternationalShipment internationalShipment = (InternationalShipment) shipment; //
        double totalWeight = 0;
        // double declaredValue = 0; // Jika ada informasi nilai barang

        if (internationalShipment.getParcels() == null || internationalShipment.getParcels().isEmpty()) { //
            return 0; // Atau biaya minimum jika ada
        }

        for (Parcel parcel : internationalShipment.getParcels()) { //
            totalWeight += parcel.getWeight(); //
            // Jika parcel memiliki declared value:
            // declaredValue += parcel.getDeclaredValue();
        }

        double shippingCost = totalWeight * BASE_COST_PER_KG_INTERNATIONAL;

        // Biaya tambahan berdasarkan negara tujuan
        String countryCode = internationalShipment.getCountryCode(); //
        shippingCost += getCountrySpecificSurcharge(countryCode);

        // Biaya proses pabean
        double customsFee = CUSTOMS_PROCESSING_FEE_BASE;
        CustomsInformation customsInfo = internationalShipment.getCustomsInformation(); //
        if (customsInfo != null && customsInfo.getTaxCode() != null) { //
            // Biaya tambahan berdasarkan tax code atau kompleksitas pabean
            // customsFee += calculateAdditionalCustomsFee(customsInfo.getTaxCode());
        }
        shippingCost += customsFee;

        // Biaya asuransi (contoh jika ada nilai barang)
        // double insuranceCost = declaredValue * INSURANCE_RATE;
        // shippingCost += insuranceCost;


        // Pembulatan jika perlu
        // shippingCost = Math.round(shippingCost / 1000.0) * 1000.0;

        return shippingCost;
    }

    @Override
    public String getStrategyName() {
        return STRATEGY_NAME;
    }

    // Contoh metode helper untuk biaya tambahan per negara
    private double getCountrySpecificSurcharge(String countryCode) {
        if (countryCode == null) return 0;
        // Ini seharusnya berasal dari database atau sistem tarif yang lebih canggih
        switch (countryCode.toUpperCase()) {
            case "US": // United States
                return 100000;
            case "SG": // Singapore
                return 50000;
            case "MY": // Malaysia
                return 40000;
            case "AU": // Australia
                return 120000;
            // Tambahkan negara lain
            default:
                return 75000; // Biaya tambahan default untuk negara lain
        }
    }

    // Contoh metode helper untuk biaya pabean tambahan
    // private double calculateAdditionalCustomsFee(String taxCode) {
    //     // Logika berdasarkan kode pajak
    //     return 0;
    // }
}