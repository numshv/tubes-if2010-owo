package com.labpro.service.notification;

import java.util.List; // Import ArrayList
import java.util.concurrent.CopyOnWriteArrayList;

import com.labpro.model.entity.Shipment; // Import CopyOnWriteArrayList untuk thread safety
import com.labpro.model.enums.ShipmentStatus;

public class StatusNotifier {

   // Menggunakan CopyOnWriteArrayList untuk thread-safety saat iterasi dan modifikasi
   private List<StatusObserver> observers;

   public StatusNotifier() {
       this.observers = new CopyOnWriteArrayList<>(); // Inisialisasi list observers
   }

   /**
    * Menambahkan observer ke daftar.
    * @param observer Observer yang akan ditambahkan.
    */
   public void addObserver(StatusObserver observer) {
       if (observer != null && !observers.contains(observer)) {
           observers.add(observer);
       }
   }

   /**
    * Menghapus observer dari daftar.
    * @param observer Observer yang akan dihapus.
    */
   public void removeObserver(StatusObserver observer) {
       if (observer != null) {
           observers.remove(observer);
       }
   }

   /**
    * Memberi tahu semua observer yang terdaftar tentang perubahan status shipment.
    * @param shipment Objek Shipment yang statusnya berubah.
    * @param oldStatus Status lama shipment.
    * @param newStatus Status baru shipment.
    */
   public void notifyObservers(Shipment shipment, ShipmentStatus oldStatus, ShipmentStatus newStatus) {
       if (shipment == null || newStatus == null) {
           System.err.println("Shipment or newStatus cannot be null when notifying observers.");
           return;
       }
       // Iterasi melalui salinan daftar untuk menghindari ConcurrentModificationException
       // Jika menggunakan CopyOnWriteArrayList, iterasi langsung aman.
       for (StatusObserver observer : observers) {
           try {
               observer.onStatusChanged(shipment, oldStatus, newStatus);
           } catch (Exception e) {
               // Tangani exception yang mungkin terjadi di observer
               // agar tidak menghentikan notifikasi ke observer lain.
               System.err.println("Error notifying observer " + observer.getClass().getName() +
                                  " about status change for shipment " + shipment.getId() + ": " + e.getMessage());
               // Pertimbangkan logging yang lebih baik di sini.
           }
       }
   }
}