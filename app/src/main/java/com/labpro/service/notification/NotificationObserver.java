package com.labpro.service.notification;

import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.user.User; //
import com.labpro.util.EventListener; // Untuk mengirim notifikasi ke Admin/User tertentu
// Pertimbangkan untuk menginject UserSession jika ingin mendapatkan admin secara dinamis
// import com.labpro.util.UserSession;


public class NotificationObserver implements StatusObserver, EventListener { //

    private NotificationService notificationService;

    public NotificationObserver(NotificationService notificationService) {
        if (notificationService == null) {
            throw new IllegalArgumentException("NotificationService cannot be null for NotificationObserver.");
        }
        this.notificationService = notificationService;
    }

    /**
     * Dipanggil ketika status shipment berubah.
     * Mengirim notifikasi tentang perubahan status ini.
     * @param shipment Shipment yang statusnya berubah.
     * @param oldStatus Status lama.
     * @param newStatus Status baru.
     */
    @Override
    public void onStatusChanged(Shipment shipment, ShipmentStatus oldStatus, ShipmentStatus newStatus) {
        if (shipment == null || newStatus == null) return;

        String message = String.format("Shipment ID %s status changed from %s to %s. No Resi: %d. Recipient: %s.",
                shipment.getId(),
                oldStatus != null ? oldStatus.toString() : "UNKNOWN",
                newStatus.toString(),
                shipment.getNoResi(), //
                shipment.getRecipientName()); //

        // Kirim notifikasi. Bisa ke user admin atau user terkait lainnya.
        // Untuk contoh, kirim sebagai notifikasi sistem (user null)
        notificationService.sendNotificationAsync(message, null);
    }

    /**
     * Menangani event umum dari EventBus.
     * @param eventType Tipe event.
     * @param data Data event.
     */
    @Override
    public void handle(String eventType, Object data) {
        String notificationMessage = null;
        User targetUser = null; // Bisa diisi jika event spesifik untuk user tertentu

        switch (eventType) {
            case "SHIPMENT_CREATED":
                if (data instanceof Shipment) {
                    Shipment shipment = (Shipment) data;
                    notificationMessage = String.format("New shipment created: ID %s, No Resi %d, Destination: %s, Recipient: %s.",
                            shipment.getId(), shipment.getNoResi(), shipment.getDestination(), shipment.getRecipientName()); //
                }
                break;
            case "SHIPMENT_UPDATED":
                if (data instanceof Shipment) {
                    Shipment shipment = (Shipment) data;
                    notificationMessage = String.format("Shipment ID %s has been updated. No Resi: %d.", shipment.getId(), shipment.getNoResi()); //
                }
                break;
            case "SHIPMENT_DELETED":
                if (data instanceof String) { // Asumsi data adalah ID shipment yang dihapus
                    String shipmentId = (String) data;
                    notificationMessage = String.format("Shipment ID %s has been deleted.", shipmentId);
                }
                break;
            case "COURIER_ASSIGNED": // Event ini mungkin tidak ada, ShipmentController mempublish "SHIPMENT_COURIER_ASSIGNED"
                                      // Sesuaikan dengan event yang benar-benar ada
                if (data instanceof Shipment) {
                     Shipment shipment = (Shipment) data;
                     if (shipment.getAssignedCourier() != null) { //
                        notificationMessage = String.format("Courier %s assigned to Shipment ID %s (No Resi: %d).",
                            shipment.getAssignedCourier().getName(), shipment.getId(), shipment.getNoResi()); //
                     }
                }
                break;
            // Tambahkan case untuk event lain yang relevan (PARCEL_CREATED, COURIER_CREATED, etc.)
            // case "PARCEL_CREATED":
            //     if (data instanceof com.labpro.model.entity.Parcel) {
            //         com.labpro.model.entity.Parcel parcel = (com.labpro.model.entity.Parcel) data;
            //         notificationMessage = "New parcel created: ID " + parcel.getId();
            //     }
            //     break;

            default:
                // Abaikan event yang tidak dikenal atau tidak ingin dinotifikasi
                break;
        }

        if (notificationMessage != null) {
            notificationService.sendNotificationAsync(notificationMessage, targetUser);
        }
    }
}