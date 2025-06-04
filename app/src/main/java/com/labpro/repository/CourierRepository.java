package com.labpro.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors; // Ditambahkan untuk findActive alternatif

import com.labpro.datastore.DataStoreAdapter;
import com.labpro.model.entity.Courier;

public class CourierRepository extends BaseRepository<Courier> {

    public CourierRepository(DataStoreAdapter<Courier> dataAdapter, List<Courier> entities) {
        super(dataAdapter, entities);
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
}
