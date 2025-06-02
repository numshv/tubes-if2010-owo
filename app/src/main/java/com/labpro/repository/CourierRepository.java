package com.labpro.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.labpro.model.entity.Courier;

public class CourierRepository extends BaseRepository<Courier> {

    public CourierRepository() {
        // this.dataAdapter = new DataStoreAdapter<>(Courier.class); // xml or json
        this.entities = new ArrayList<>();
    }

    public Optional<Courier> findById(String id) {
        for (Courier courier : entities) {
            if (courier.getId().equalsIgnoreCase(id)) {
                return Optional.of(courier);
            }
        }
        return Optional.empty();
    }

    public List<Courier> findActive() {
        List<Courier> activeCouriers = new ArrayList<>();
        for (Courier courier : entities) {
            if (courier.isActive()) {
                activeCouriers.add(courier);
            }
        }
        return activeCouriers;
    }

    public boolean softDelete(String id) {
        Optional<Courier> optionalCourier = findById(id);
        if (optionalCourier.isPresent()) {
            Courier courier = optionalCourier.get();
            courier.setActive(false);
            return true;
        }
        return false; // Not found
    }
}
