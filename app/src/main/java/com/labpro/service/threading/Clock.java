package com.labpro.service.threading;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

public class Clock {

    // Properti yang bisa di-observe oleh GUI (misal, di-bind ke sebuah Label)
    private final StringProperty currentTime;
    private final DateTimeFormatter formatter;
    private ScheduledFuture<?> clockTaskFuture;

    public Clock() {
        this.currentTime = new SimpleStringProperty("Loading...");
        this.formatter = DateTimeFormatter.ofPattern("              HH:mm, \nEEEE, dd MMMM yyyy");
    }

    /**
     * Memulai jam. Tugas akan dijadwalkan untuk berjalan setiap detik.
     */
    public void start() {
        // Pastikan tidak ada task yang berjalan sebelum memulai yang baru
        if (clockTaskFuture == null || clockTaskFuture.isDone()) {
            Runnable updateTimeTask = () -> {
                LocalDateTime now = LocalDateTime.now();
                String formattedTime = formatter.format(now);
                // Update UI harus dijalankan di JavaFX Application Thread
                Platform.runLater(() -> currentTime.set(formattedTime));
            };

            // Gunakan ThreadManager untuk menjadwalkan update setiap 1 detik
            this.clockTaskFuture = ThreadManager.getInstance().scheduleAtFixedRate(updateTimeTask, 0, 1, TimeUnit.SECONDS);
        }
    }

    /**
     * Menghentikan jam dan membatalkan tugas terjadwal.
     */
    public void stop() {
        if (clockTaskFuture != null && !clockTaskFuture.isDone()) {
            // true berarti interrupt task jika sedang berjalan
            clockTaskFuture.cancel(true);
        }
    }

    /**
     * Mengembalikan StringProperty yang berisi waktu saat ini.
     * GUI dapat melakukan observe pada properti ini.
     * @return StringProperty waktu saat ini.
     */
    public StringProperty currentTimeProperty() {
        return this.currentTime;
    }
}