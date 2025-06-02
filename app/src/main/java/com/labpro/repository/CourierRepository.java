package com.labpro.repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.model.entity.Courier;

// Menjadikan CourierRepository sebagai turunan dari BaseRepository
public class CourierRepository extends BaseRepository<Courier> {

    // Konstruktor untuk menerima data adapter
    public CourierRepository(DataStoreAdapter<Courier> dataAdapter) {
        this.dataAdapter = dataAdapter;
        // Memuat data saat repository pertama kali dibuat
        this.entities = dataAdapter.read("app/src/main/data/couriers.json");
    }

    // Mengambil semua data kurir dari list yang sudah dimuat
    public List<Courier> findAll() {
        return this.entities;
    }

    public Optional<Courier> findByName(String name) {
        return entities.stream()
                .filter(c -> c.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Courier> findActive() {
        return entities.stream()
                .filter(Courier::isActive)
                .collect(Collectors.toList());
    }

    public List<Courier> findAvailable() {
        // TODO: Implementasi metode ini
        return null;
    }

    public boolean softDelete(String id) {
        // TODO: Implementasi metode ini
        return false;
    }
}
