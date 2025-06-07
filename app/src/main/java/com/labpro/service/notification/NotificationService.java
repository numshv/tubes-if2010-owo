package com.labpro.service.notification;

import java.util.List; // Import ArrayList
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

import com.labpro.model.user.User; // Import CopyOnWriteArrayList
import com.labpro.service.threading.ThreadManager;

public class NotificationService {

    private ThreadManager threadManager;
    // Menggunakan CopyOnWriteArrayList untuk thread-safety
    private List<NotificationListener> listeners;

    public NotificationService() {
        this.threadManager = ThreadManager.getInstance(); // Dapatkan instance ThreadManager
        this.listeners = new CopyOnWriteArrayList<>(); // Inisialisasi list listeners
    }

    /**
     * Menambahkan listener ke daftar.
     * @param listener Listener yang akan ditambahkan.
     */
    public void addListener(NotificationListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Menghapus listener dari daftar.
     * @param listener Listener yang akan dihapus.
     */
    public void removeListener(NotificationListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    /**
     * Mengirim notifikasi secara sinkron ke semua listener yang terdaftar.
     * @param message Pesan notifikasi.
     * @param user User target notifikasi (bisa null jika notifikasi sistem).
     */
    public void sendNotification(String message, User user) {
        if (message == null || message.trim().isEmpty()) {
            System.err.println("Notification message cannot be null or empty.");
            return;
        }

        String finalMessage = (user != null) ?
                              "Notification for " + user.getUsername() + ": " + message :
                              "System Notification: " + message;

        // Iterasi melalui salinan daftar untuk menghindari ConcurrentModificationException
        // Jika menggunakan CopyOnWriteArrayList, iterasi langsung aman.
        for (NotificationListener listener : listeners) {
            try {
                listener.onNotificationReceived(finalMessage, user); //
            } catch (Exception e) {
                System.err.println("Error sending notification to listener " +
                                   listener.getClass().getName() + ": " + e.getMessage());
                // Pertimbangkan logging yang lebih baik.
            }
        }
    }

    /**
     * Mengirim notifikasi secara asinkron ke semua listener yang terdaftar.
     * @param message Pesan notifikasi.
     * @param user User target notifikasi (bisa null jika notifikasi sistem).
     * @return CompletableFuture<Void> yang selesai ketika semua notifikasi telah coba dikirim.
     */
    public CompletableFuture<Void> sendNotificationAsync(String message, User user) {
        if (message == null || message.trim().isEmpty()) {
            System.err.println("Async notification message cannot be null or empty.");
            return CompletableFuture.completedFuture(null);
        }

        String finalMessage = (user != null) ?
                              "Async Notification for " + user.getUsername() + ": " + message :
                              "Async System Notification: " + message;

        // Karena threadManager.submitTask tidak mengembalikan Future,
        // kita tidak bisa menggunakan CompletableFuture.allOf() untuk menunggu semua selesai.
        // Pendekatan ini akan menjalankan setiap listener.onNotificationReceived secara asinkron.
        // CompletableFuture yang dikembalikan akan resolve setelah semua task di-submit.
        for (NotificationListener listener : listeners) {
            Runnable notificationTask = () -> {
                try {
                    listener.onNotificationReceived(finalMessage, user); //
                } catch (Exception e) {
                    System.err.println("Error sending async notification to listener " +
                                       listener.getClass().getName() + ": " + e.getMessage());
                    // Pertimbangkan logging yang lebih baik.
                }
            };
            threadManager.submitTask(notificationTask); //
        }

        // Mengembalikan CompletableFuture yang langsung selesai, menandakan bahwa
        // semua tugas telah diserahkan ke ThreadManager.
        return CompletableFuture.completedFuture(null);
    }
}