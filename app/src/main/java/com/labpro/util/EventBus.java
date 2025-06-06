package com.labpro.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EventBus {

    private static final EventBus instance = new EventBus();
    // Menggunakan ConcurrentHashMap untuk thread-safety jika event di-post dari thread berbeda
    private final Map<String, List<EventListener>> listeners;
    // ExecutorService untuk postAsync
    private final ExecutorService executorService;


    private EventBus() {
        this.listeners = new HashMap<>(); //
        // Thread pool untuk menangani event asynchronous. Ukuran bisa disesuaikan.
        this.executorService = Executors.newCachedThreadPool(); // Atau newFixedThreadPool(n)
    }

    public static EventBus getInstance() {
        return instance; //
    }

    /**
     * Mendaftarkan listener untuk tipe event tertentu.
     * @param eventType Tipe event yang ingin didengarkan.
     * @param listener Objek EventListener yang akan menangani event.
     */
    public synchronized void subscribe(String eventType, EventListener listener) { //
        if (eventType == null || eventType.trim().isEmpty() || listener == null) {
            System.err.println("Event type or listener cannot be null or empty for subscribe.");
            return;
        }
        // Dapatkan list listener untuk eventType ini, atau buat baru jika belum ada.
        // computeIfAbsent lebih aman untuk concurrency daripada get + put.
        this.listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }

    /**
     * Membatalkan pendaftaran listener untuk tipe event tertentu.
     * @param eventType Tipe event.
     * @param listener Objek EventListener yang akan dibatalkan pendaftarannya.
     */
    public synchronized void unsubscribe(String eventType, EventListener listener) { //
        if (eventType == null || eventType.trim().isEmpty() || listener == null) {
            System.err.println("Event type or listener cannot be null or empty for unsubscribe.");
            return;
        }
        List<EventListener> eventListeners = this.listeners.get(eventType);
        if (eventListeners != null) {
            eventListeners.remove(listener);
            // Jika tidak ada listener lagi untuk eventType ini, hapus entry dari map.
            if (eventListeners.isEmpty()) {
                this.listeners.remove(eventType);
            }
        }
    }

    /**
     * Mengirimkan event ke semua listener yang terdaftar untuk tipe event tersebut.
     * Event akan ditangani secara sinkron di thread pemanggil.
     * @param eventType Tipe event yang dikirim.
     * @param data Data atau payload event.
     */
    public void post(String eventType, Object data) { //
        if (eventType == null || eventType.trim().isEmpty()) {
            System.err.println("Event type cannot be null or empty for post.");
            return;
        }
        List<EventListener> eventListeners;
        synchronized (this) {
            // Buat salinan list listener untuk menghindari ConcurrentModificationException
            // jika ada listener yang mencoba unsubscribe saat iterasi.
            eventListeners = this.listeners.get(eventType) != null ? new ArrayList<>(this.listeners.get(eventType)) : null;
        }

        if (eventListeners != null) {
            for (EventListener listener : eventListeners) {
                try {
                    listener.handle(eventType, data); //
                } catch (Exception e) {
                    // Tangani exception yang mungkin terjadi di handler listener
                    // agar tidak mengganggu pengiriman event ke listener lain.
                    System.err.println("Error handling event " + eventType + " in listener " + listener.getClass().getName() + ": " + e.getMessage());
                    // Anda mungkin ingin menggunakan sistem logging yang lebih baik di sini.
                }
            }
        }
    }

    /**
     * Mengirimkan event secara asynchronous ke semua listener yang terdaftar.
     * Setiap listener akan menangani event di thread terpisah dari thread pool.
     * @param eventType Tipe event yang dikirim.
     * @param data Data atau payload event.
     * @return CompletableFuture<Void> yang selesai ketika semua listener telah dipanggil (namun belum tentu selesai menangani event).
     */
    public CompletableFuture<Void> postAsync(String eventType, Object data) { //
        if (eventType == null || eventType.trim().isEmpty()) {
            System.err.println("Event type cannot be null or empty for postAsync.");
            return CompletableFuture.completedFuture(null);
        }

        List<EventListener> eventListenersSnapshot;
        synchronized (this) {
            eventListenersSnapshot = this.listeners.get(eventType) != null ? new ArrayList<>(this.listeners.get(eventType)) : null;
        }

        if (eventListenersSnapshot != null && !eventListenersSnapshot.isEmpty()) {
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            for (EventListener listener : eventListenersSnapshot) {
                futures.add(CompletableFuture.runAsync(() -> {
                    try {
                        listener.handle(eventType, data); //
                    } catch (Exception e) {
                        System.err.println("Error handling async event " + eventType + " in listener " + listener.getClass().getName() + ": " + e.getMessage());
                    }
                }, executorService));
            }
            // Mengembalikan future yang selesai ketika semua task individu selesai.
            return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
        }
        return CompletableFuture.completedFuture(null); //
    }

    /**
     * Membersihkan semua listener. Berguna untuk testing atau shutdown.
     */
    public synchronized void clearAllListeners() {
        this.listeners.clear();
    }

    /**
     * Menghentikan thread pool executor service. Panggil saat aplikasi ditutup.
     */
    public void shutdown() {
        if (executorService != null && !executorService.isShutdown()) {
            executorService.shutdown();
        }
    }
}