package com.labpro.service.factory;

import java.util.Map;

import com.labpro.exception.ShipmentException;
import com.labpro.model.entity.DomesticShipment; // Import Shipment
import com.labpro.model.enums.ShipmentType;

public class DomesticShipmentFactory extends ShipmentFactory {

   public DomesticShipmentFactory() {
       // Konstruktor default, bisa kosong jika tidak ada inisialisasi spesifik.
   }

    /**
    * Membuat objek DomesticShipment.
    * @param type Tipe pengiriman, harus DOMESTIC.
    * @param params Peta parameter yang diperlukan (destination, senderName, senderPhone,
    * recipientName, recipientPhone, provinceCode).
    * @return Objek DomesticShipment yang baru dibuat.
    * @throws ShipmentException Jika terjadi kesalahan selama pembuatan pengiriman.
    * @throws IllegalArgumentException Jika tipe pengiriman bukan DOMESTIC atau parameter tidak valid.
    */
   @Override
   public DomesticShipment createShipment(ShipmentType type, Map<String, Object> params) throws ShipmentException, IllegalArgumentException {
       super.validateParams(params); // Panggil validasi dari superclass

       if (type != ShipmentType.DOMESTIC) {
           throw new IllegalArgumentException("Invalid shipment type for DomesticShipmentFactory. Expected DOMESTIC, got " + type);
       }

       String provinceCode = (String) params.get("provinceCode");
       if (provinceCode == null || provinceCode.trim().isEmpty()) {
           throw new IllegalArgumentException("Province code cannot be null or empty for domestic shipment.");
       }
       // Validasi tambahan untuk provinceCode jika diperlukan (misalnya format)
       // if (!provinceCode.matches("^[A-Z]{3}$")) {
       //     throw new IllegalArgumentException("Invalid province code format. Must be 3 uppercase letters.");
       // }


       try {
           System.out.println(params.get("recipientPhone"));
           System.out.println(params.get("provinceCode"));
           DomesticShipment shipment = new DomesticShipment(
                   (String) params.get("destination"),
                   (String) params.get("senderName"),
                   (String) params.get("senderPhone"),
                   (String) params.get("recipientName"),
                   (String) params.get("recipientPhone"),
                   provinceCode
           );
           // Konstruktor DomesticShipment sudah memanggil validate() internal.
           return shipment;
       } catch (IllegalArgumentException e) { // Tangkap dari konstruktor DomesticShipment jika ada
           throw new IllegalArgumentException("Error creating domestic shipment: " + e.getMessage(), e);
       }
       // Tidak perlu lagi memanggil shipment.validate() di sini karena sudah di constructor DomesticShipment
   }
}