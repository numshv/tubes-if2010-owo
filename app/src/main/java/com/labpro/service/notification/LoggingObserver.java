package com.labpro.service.notification;

import java.util.logging.Level;
import java.util.logging.Logger;

import com.labpro.model.entity.Shipment; // Import Level
import com.labpro.model.enums.ShipmentStatus;

public class LoggingObserver implements StatusObserver { //

    // Logger sebaiknya static final jika umum untuk semua instance kelas ini
    private static final Logger logger = Logger.getLogger(LoggingObserver.class.getName());

    public LoggingObserver() {
        // Konstruktor bisa kosong jika logger sudah static
        // Atau jika ingin logger instance: this.logger = Logger.getLogger(LoggingObserver.class.getName() + "." + System.identityHashCode(this));
    }

    /**
     * Mencatat perubahan status shipment ke log.
     * @param shipment Shipment yang statusnya berubah.
     * @param oldStatus Status lama.
     * @param newStatus Status baru.
     */
    @Override
    public void onStatusChanged(Shipment shipment, ShipmentStatus oldStatus, ShipmentStatus newStatus) {
        if (shipment == null || newStatus == null) {
            logger.log(Level.WARNING, "Attempted to log status change with null shipment or newStatus.");
            return;
        }

        String message = String.format("Shipment ID: %s (No. Resi: %d) status changed from [%s] to [%s]. Recipient: %s, Destination: %s.",
                shipment.getId(),
                shipment.getNoResi(), //
                oldStatus != null ? oldStatus.toString() : "UNKNOWN",
                newStatus.toString(),
                shipment.getRecipientName(), //
                shipment.getDestination() //
        );
        logger.log(Level.INFO, message);
    }
}