package com.labpro.service.factory;

import java.util.Map;

import com.labpro.exception.ShipmentException;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.ShipmentType; // Diperlukan untuk validasi
import com.labpro.util.ValidationUtils; // Import ValidationUtils

public abstract class ShipmentFactory {

   /**
    * Metode abstract untuk membuat objek Shipment.
    * Implementasi spesifik akan disediakan oleh subclass (DomesticShipmentFactory, InternationalShipmentFactory).
    * @param type Tipe pengiriman (DOMESTIC atau INTERNATIONAL).
    * @param params Peta parameter yang diperlukan untuk membuat pengiriman.
    * @return Objek Shipment yang baru dibuat.
    * @throws ShipmentException Jika terjadi kesalahan selama pembuatan pengiriman.
    * @throws IllegalArgumentException Jika parameter tidak valid.
    */
   public abstract Shipment createShipment(ShipmentType type, Map<String, Object> params) throws ShipmentException, IllegalArgumentException;

   /**
    * Memvalidasi parameter umum yang diperlukan untuk semua jenis pengiriman.
    * Subclass dapat memanggil metode ini dan menambahkan validasi spesifik mereka sendiri.
    * @param params Peta parameter yang akan divalidasi.
    * @throws IllegalArgumentException Jika ada parameter yang hilang atau tidak valid.
    */
   protected void validateParams(Map<String, Object> params) throws IllegalArgumentException {
       if (params == null) {
           throw new IllegalArgumentException("Parameter map cannot be null.");
       }

       String destination = (String) params.get("destination");
       if (destination == null || destination.trim().isEmpty()) {
           throw new IllegalArgumentException("Destination cannot be null or empty.");
       }

       String senderName = (String) params.get("senderName");
       if (senderName == null || senderName.trim().isEmpty()) {
           throw new IllegalArgumentException("Sender name cannot be null or empty.");
       }
       if (!ValidationUtils.validateName(senderName)) { //
           throw new IllegalArgumentException("Invalid sender name format.");
       }

       String senderPhone = (String) params.get("senderPhone");
       if (senderPhone == null || senderPhone.trim().isEmpty()) {
           throw new IllegalArgumentException("Sender phone cannot be null or empty.");
       }
       if (!ValidationUtils.validatePhoneNumber(senderPhone)) { //
           throw new IllegalArgumentException("Invalid sender phone number format.");
       }

       String recipientName = (String) params.get("recipientName");
       if (recipientName == null || recipientName.trim().isEmpty()) {
           throw new IllegalArgumentException("Recipient name cannot be null or empty.");
       }
       if (!ValidationUtils.validateName(recipientName)) { //
           throw new IllegalArgumentException("Invalid recipient name format.");
       }

       String recipientPhone = (String) params.get("recipientPhone");
       if (recipientPhone == null || recipientPhone.trim().isEmpty()) {
           throw new IllegalArgumentException("Recipient phone cannot be null or empty.");
       }
       if (!ValidationUtils.validatePhoneNumber(recipientPhone)) { //
           throw new IllegalArgumentException("Invalid recipient phone number format.");
       }
   }
}