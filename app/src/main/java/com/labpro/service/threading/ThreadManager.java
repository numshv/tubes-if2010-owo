package com.labpro.service.threading;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit; 

public class ThreadManager {

    private static final ThreadManager instance = new ThreadManager();
    private final ExecutorService executorService;
    private final ScheduledExecutorService scheduledService;

    private ThreadManager() {
        // Inisialisasi thread pool untuk kedua jenis service.
        // Jumlah thread dapat disesuaikan sesuai kebutuhan aplikasi.
        this.executorService = Executors.newFixedThreadPool(4);
        this.scheduledService = Executors.newScheduledThreadPool(2);
    }

    public static ThreadManager getInstance() {
        return instance;
    }

    /**
     * Menjalankan tugas (task) secara asynchronous menggunakan executor service.
     * @param task Runnable task yang akan dieksekusi.
     */
    public void submitTask(Runnable task) {
        if (task != null) {
            executorService.submit(task);
        }
    }

    /**
     * Menjadwalkan tugas untuk dieksekusi setelah jeda waktu tertentu.
     * @param task Runnable task yang akan dieksekusi.
     * @param delay Waktu tunda sebelum eksekusi.
     * @param unit Satuan waktu untuk parameter delay.
     */
    public void scheduleTask(Runnable task, long delay, TimeUnit unit) {
        if (task != null) {
            scheduledService.schedule(task, delay, unit);
        }
    }

    /**
     * Menjadwalkan tugas untuk dieksekusi secara berulang dengan jeda waktu tetap.
     * @param task Tugas yang akan dijalankan.
     * @param initialDelay Waktu tunda awal.
     * @param period Jeda waktu antar eksekusi.
     * @param unit Satuan waktu untuk parameter delay dan period.
     * @return ScheduledFuture yang merepresentasikan tugas yang tertunda.
     */
    public ScheduledFuture<?> scheduleAtFixedRate(Runnable task, long initialDelay, long period, TimeUnit unit) {
        if (task != null) {
            return scheduledService.scheduleAtFixedRate(task, initialDelay, period, unit);
        }
        return null;
    }

    /**
     * Menghentikan semua thread pool dengan aman.
     * Metode ini akan mencoba menghentikan service secara teratur,
     * dan akan melakukan shutdown paksa jika tugas tidak selesai dalam 60 detik.
     */
    public void shutdown() {
        executorService.shutdown();
        scheduledService.shutdown();
        try {
            if (!executorService.awaitTermination(60, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
            if (!scheduledService.awaitTermination(60, TimeUnit.SECONDS)) {
                scheduledService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            scheduledService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}