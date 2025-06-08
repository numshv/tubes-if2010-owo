package com.labpro.service.shipping;

import com.labpro.model.entity.DomesticShipment; //
import com.labpro.model.entity.Parcel; //
import com.labpro.model.entity.Shipment; //

public class DomesticShippingStrategy implements ShippingCostStrategy {

    private static final String STRATEGY_NAME = "DOMESTIC_SHIPPING";
    private static final double BASE_COST_PER_KG = 5000; // Contoh biaya dasar per kg
    private static final double COST_PER_VOLUME_UNIT = 10; // Contoh biaya per cm³ (jika volume besar)
    private static final double MINIMUM_COST = 10000; // Contoh biaya minimum

    public DomesticShippingStrategy() {
        // Konstruktor default, bisa kosong atau inisialisasi parameter jika ada
    }

    @Override
    public double calculateCost(Shipment shipment) {
        if (!(shipment instanceof DomesticShipment)) { //
            // Strategi ini hanya untuk DomesticShipment
            // Bisa throw exception atau return nilai error/default
            System.err.println("DomesticShippingStrategy hanya dapat menghitung biaya untuk DomesticShipment.");
            return 0.0; // Atau throw new IllegalArgumentException(...)
        }

        DomesticShipment domesticShipment = (DomesticShipment) shipment; //
        double totalWeight = 0;
        double totalVolume = 0; // Dalam cm³

        if (domesticShipment.getParcels() == null || domesticShipment.getParcels().isEmpty()) { //
            return MINIMUM_COST; // Biaya minimum jika tidak ada parcel (atau bisa juga 0)
        }

        for (Parcel parcel : domesticShipment.getParcels()) { //
            totalWeight += parcel.getWeight(); // Asumsi weight dalam KG
            if (parcel.getDimensions() != null) { //
                // Asumsi getVolume() dari Dimension3D mengembalikan volume dalam satuan yang konsisten (misal cm³)
                totalVolume += parcel.getDimensions().getVolume(); //
            }
        }

        double costByWeight = totalWeight * BASE_COST_PER_KG;
        double costByVolume = totalVolume * COST_PER_VOLUME_UNIT;

        // Logika bisa lebih kompleks, misalnya:
        // - Menggunakan biaya yang lebih tinggi antara berat aktual dan berat volumetrik.
        // - Menambahkan biaya berdasarkan provinceCode (misal, tabel tarif antar provinsi).
        // String provinceCode = domesticShipment.getProvinceCode(); //
        // double provinceMultiplier = getProvinceMultiplier(provinceCode);
        // cost = Math.max(costByWeight, costByVolume) * provinceMultiplier;

        double calculatedCost = Math.max(costByWeight, costByVolume); // Contoh: ambil yang terbesar

        // Terapkan biaya minimum
        calculatedCost = Math.max(calculatedCost, MINIMUM_COST);

        // Pembulatan jika perlu
        // calculatedCost = Math.round(calculatedCost / 1000.0) * 1000.0; // Bulatkan ke ribuan terdekat

        return calculatedCost;
    }

    @Override
    public String getStrategyName() {
        return STRATEGY_NAME;
    }

    // Contoh metode helper (bisa lebih kompleks atau dari database/konfigurasi)
    // private double getProvinceMultiplier(String provinceCode) {
    //     if (provinceCode == null) return 1.0;
    //     switch (provinceCode.toUpperCase()) {
    //         case "JAB": // Jawa Barat
    //             return 1.0;
    //         case "DKI": // DKI Jakarta
    //             return 1.1;
    //         case "JAT": // Jawa Tengah
    //             return 1.2;
    //         // Tambahkan provinsi lain
    //         default:
    //             return 1.5; // Default untuk provinsi jauh
    //     }
    // }
}