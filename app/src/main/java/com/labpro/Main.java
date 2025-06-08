package com.labpro;

import com.labpro.datastore.DataStore;
import com.labpro.exception.DataStoreException;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.user.User;
import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;
import com.labpro.repository.UserRepository;

import javafx.application.Application;

public class Main {

    /**
     * Metode ini mempersiapkan semua data yang dibutuhkan aplikasi.
     */
    private static void initializeDataStore() {
        System.out.println("Initializing DataStore and registering repositories...");
        DataStore dataStore = DataStore.getInstance();

        // Daftarkan semua repository
        dataStore.register(Parcel.class, new ParcelRepository());
        dataStore.register(Shipment.class, new ShipmentRepository());
        dataStore.register(Courier.class, new CourierRepository());
        dataStore.register(User.class, new UserRepository());
        
        System.out.println("All repositories registered.");

        // Muat data dari file JSON
        try {
            dataStore.load("json");
            System.out.println("Data successfully loaded from JSON.");
            initializeIdSequences(dataStore);
        } catch (DataStoreException e) {
            System.err.println("Failed to load data from JSON files. Check file paths and content.");
            e.printStackTrace();
        }
    }

    private static void initializeIdSequences(DataStore dataStore) {
        System.out.println("Initializing ID sequences...");

        // Inisialisasi untuk Courier
        CourierRepository courierRepo = (CourierRepository) dataStore.getRepository(Courier.class);
        if (courierRepo != null) {
            long maxCourierId = courierRepo.findAll().stream()
                .map(courier -> courier.getId().replaceAll("[^0-9]", "")) // Ambil angka dari ID
                .filter(s -> !s.isEmpty())
                .mapToLong(Long::parseLong)
                .max()
                .orElse(0L); // Jika tidak ada data, mulai dari 0
            Courier.initializeCourierEntityIdSequence(maxCourierId);
            System.out.println("Courier ID sequence initialized to start after: " + maxCourierId);
        }

        // Inisialisasi untuk User
        UserRepository userRepo = (UserRepository) dataStore.getRepository(User.class);
        if (userRepo != null) {
            long maxUserId = userRepo.findAll().stream()
                .map(user -> user.getId().replaceAll("[^0-9]", "")) // Ambil angka dari ID
                .filter(s -> !s.isEmpty())
                .mapToLong(Long::parseLong)
                .max()
                .orElse(0L); // Jika tidak ada data, mulai dari 0
            User.initializeGeneralUserIdSequence(maxUserId);
            System.out.println("User ID sequence initialized to start after: " + maxUserId);
        }
    }

    /**
     * Ini adalah titik masuk utama aplikasi Anda.
     */
    public static void main(String[] args) {
        // Langkah 1: Muat semua data dari file.
        initializeDataStore();

        System.out.println("\n--- DATASTORE CONTENT CHECK ---");
        try {
            // Ambil repository untuk masing-masing tipe data
            ShipmentRepository shipmentRepo = (ShipmentRepository) DataStore.getInstance().getRepository(Shipment.class);
            ParcelRepository parcelRepo = (ParcelRepository) DataStore.getInstance().getRepository(Parcel.class);
            CourierRepository courierRepo = (CourierRepository) DataStore.getInstance().getRepository(Courier.class);

            // Cek apakah repository tidak null, lalu cetak ukurannya
            if (shipmentRepo != null) {
                System.out.println("Jumlah Shipment yang dimuat: " + shipmentRepo.findAll().size());
            } else {
                System.out.println("ShipmentRepository tidak ditemukan.");
            }

            if (parcelRepo != null) {
                System.out.println("Jumlah Parcel yang dimuat: " + parcelRepo.findAll().size());
            } else {
                System.out.println("ParcelRepository tidak ditemukan.");
            }

            if (courierRepo != null) {
                System.out.println("Jumlah Courier yang dimuat: " + courierRepo.findAll().size());
            } else {
                System.out.println("CourierRepository tidak ditemukan.");
            }

        } catch (Exception e) {
            System.err.println("Gagal saat memeriksa isi datastore: " + e.getMessage());
        }
        System.out.println("--- END CHECK ---\n");
        
        // Langkah 2: Setelah data siap, luncurkan aplikasi JavaFX (App.class).
        Application.launch(App.class, args);
    }
}