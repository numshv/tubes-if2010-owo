package com.labpro.repository;

import java.util.List;
import java.util.Optional;

import com.labpro.model.entity.Courier;

public class CourierRepository {

    public CourierRepository() {
        // TODO: Implementasi konstruktor default
    }

    public Optional<Courier> findByName(String name) {
        // TODO: Implementasi metode ini
        return null;
    }

    public List<Courier> findActive() {
        // TODO: Implementasi metode ini
        return null;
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
