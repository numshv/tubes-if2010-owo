package com.labpro.service.factory;

import java.util.Map;

import com.labpro.exception.ShipmentException;
import com.labpro.exception.ValidationException; // Import Shipment
import com.labpro.model.entity.CustomsInformation; // Import CustomsInformation
import com.labpro.model.entity.InternationalShipment;
import com.labpro.model.enums.ShipmentType;

public class InternationalShipmentFactory extends ShipmentFactory {

   public InternationalShipmentFactory() {
       // Konstruktor default, bisa kosong jika tidak ada inisialisasi spesifik.
   }

   /**
    * Membuat objek InternationalShipment.
    * @param type Tipe pengiriman, harus INTERNATIONAL.
    * @param params Peta parameter yang diperlukan (destination, senderName, senderPhone,
    * recipientName, recipientPhone, countryCode, customsInformation).
    * @return Objek InternationalShipment yang baru dibuat.
    * @throws ShipmentException Jika terjadi kesalahan selama pembuatan pengiriman.
    * @throws IllegalArgumentException Jika tipe pengiriman bukan INTERNATIONAL atau parameter tidak valid.
    */
   @Override
   public InternationalShipment createShipment(ShipmentType type, Map<String, Object> params) throws ShipmentException, IllegalArgumentException {
       super.validateParams(params); // Panggil validasi dari superclass

       if (type != ShipmentType.INTERNATIONAL) {
           throw new IllegalArgumentException("Invalid shipment type for InternationalShipmentFactory. Expected INTERNATIONAL, got " + type);
       }

       String countryCode = (String) params.get("countryCode");
       if (countryCode == null || countryCode.trim().isEmpty()) {
           throw new IllegalArgumentException("Country code cannot be null or empty for international shipment.");
       }
       // Validasi tambahan untuk countryCode jika diperlukan (misalnya format ISO)
       // if (!countryCode.matches("^[A-Z]{2}$")) {
       //     throw new IllegalArgumentException("Invalid country code format. Must be 2 uppercase letters (ISO format).");
       // }

       CustomsInformation customsInfo = (CustomsInformation) params.get("customsInformation");
       // customsInformation bisa null jika memang opsional untuk beberapa kasus,
       // atau bisa diwajibkan seperti di bawah ini:
       if (customsInfo == null) {
           throw new IllegalArgumentException("CustomsInformation cannot be null for international shipment.");
       }
       try {
           customsInfo.validate(); //
       } catch (ValidationException e) {
           throw new IllegalArgumentException("Invalid CustomsInformation: " + e.getMessage(), e);
       }


       try {
           InternationalShipment shipment = new InternationalShipment(
                   (String) params.get("destination"),
                   (String) params.get("senderName"),
                   (String) params.get("senderPhone"),
                   (String) params.get("recipientName"),
                   (String) params.get("recipientPhone"),
                   countryCode
           );
           shipment.setCustomsInformation(customsInfo); //
           // Konstruktor InternationalShipment sudah memanggil validate() internal,
           // dan setCustomsInformation juga dapat memiliki validasi.
           return shipment;
       } catch (IllegalArgumentException e) { // Tangkap dari konstruktor InternationalShipment jika ada
            throw new IllegalArgumentException("Error creating international shipment: " + e.getMessage(), e);
       }
       // Tidak perlu lagi memanggil shipment.validate() di sini karena sudah di constructor InternationalShipment
   }
}