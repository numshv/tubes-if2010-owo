package com.labpro.repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import com.labpro.model.entity.Courier; // Ditambahkan untuk findActive alternatif

public class CourierRepository extends BaseRepository<Courier> {

    public CourierRepository() {
        super(); // Ini akan memanggil konstruktor BaseRepository() yang membuat ArrayList kosong
    }

    public CourierRepository(List<Courier> entities) {
        super(entities);
    }

    /**
     * Mencari kurir berdasarkan nama (case-insensitive).
     * @param name Nama kurir yang dicari.
     * @return Optional Courier jika ditemukan.
     */
    public Optional<Courier> findByName(String name) { //
        if (name == null) {
            return Optional.empty();
        }
        return this.entities.stream()
                .filter(courier -> name.equalsIgnoreCase(courier.getName()))
                .findFirst();
    }

    /**
     * Mencari semua kurir yang aktif.
     * @return List Courier yang aktif.
     */
    public List<Courier> findActive() { //
        return this.entities.stream()
                .filter(Courier::isActive)
                .collect(Collectors.toList());
    }

    public boolean softDelete(String id) {
        Optional<Courier> optionalCourier = findById(id);
        if (optionalCourier.isPresent()) {
            Courier courier = optionalCourier.get();
            courier.softDelete();
            return true;
        }
        return false; // Not found
    }

    /**
     * Mencari kurir berdasarkan username dari user yang terhubung.
     * @param username Username yang dicari.
     * @return Optional Courier jika ditemukan.
     */
    public Optional<Courier> findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return this.entities.stream()
                .filter(courier -> courier.getUser() != null && username.equalsIgnoreCase(courier.getUser().getUsername()))
                .findFirst();
    }

    public Optional<Courier> findByUserId(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            return Optional.empty();
        }
        return this.entities.stream()
                .filter(courier -> userId.equals(courier.getUserId()))
                .findFirst();
    }
}
