package com.labpro.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;

public class ShipmentRepository extends BaseRepository<Shipment> {

    public ShipmentRepository() {
        super(); // Ini akan memanggil konstruktor BaseRepository() yang membuat ArrayList kosong
    }

    public ShipmentRepository(List<Shipment> entities) {
        super(entities);
    }

    public List<Shipment> findByStatus(ShipmentStatus status) {
        assert status != null : "ShipmentStatus must not be null";
        List<Shipment> shipmentsByStatus = new ArrayList<>();
        for (Shipment shipment : entities) {
            if (shipment.getStatus() == status) {
                shipmentsByStatus.add(shipment);
            }
        }
        return shipmentsByStatus;
    }

    public List<Shipment> findByCourier(Courier courier) {
        assert courier != null : "Courier must not be null";
        assert courier instanceof Courier : "Courier must be an instance of Courier";
        List<Shipment> shipmentsByCourier = new ArrayList<>();
        for (Shipment shipment : entities) {
            if (shipment.getAssignedCourier() != null && shipment.getAssignedCourier().equals(courier)) {
                shipmentsByCourier.add(shipment);
            }
        }
        return shipmentsByCourier;
    }

    public List<Shipment> findByType(ShipmentType type) {
        assert type != null : "ShipmentType must not be null";
        List<Shipment> shipmentsByType = new ArrayList<>();
        for (Shipment shipment : entities) {
            if (shipment.getType() != null && shipment.getType().equals(type)) {
                shipmentsByType.add(shipment);
            }
        }
        return shipmentsByType;
    }

    public List<Shipment> findByDateRange(LocalDateTime start, LocalDateTime end) {
        assert start != null : "Start date must not be null";
        assert end != null : "End date must not be null";
        List<Shipment> shipmentsByDateRange = new ArrayList<>();
        for (Shipment shipment : entities) {
            if (shipment.getCreatedDate() != null && !shipment.getCreatedDate().isBefore(start) && !shipment.getCreatedDate().isAfter(end)) {
                shipmentsByDateRange.add(shipment);
            }
        }
        return shipmentsByDateRange;
    }

    public long countByStatus(ShipmentStatus status) {
        assert status != null : "ShipmentStatus must not be null";
        long count = 0;
        for (Shipment shipment : entities) {
            if (shipment.getStatus() == status) {
                count++;
            }
        }
        return count;
    }
}
