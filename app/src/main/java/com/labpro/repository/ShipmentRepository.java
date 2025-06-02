package com.labpro.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;

public class ShipmentRepository extends BaseRepository<Shipment> {

    public ShipmentRepository() {
        // this.dataAdapter = new DataStoreAdapter<>(Courier.class); // xml or json
        this.entities = new ArrayList<>();
    }

    public List<Shipment> findByStatus(ShipmentStatus status) {
        List<Shipment> shipmentsByStatus = new ArrayList<>();
        for (Shipment shipment : entities) {
            if (shipment.getStatus() == status) {
                shipmentsByStatus.add(shipment);
            }
        }
        return shipmentsByStatus;
    }

    public List<Shipment> findByCourier(Courier courier) {
        List<Shipment> shipmentsByCourier = new ArrayList<>();
        for (Shipment shipment : entities) {
            if (shipment.getAssignedCourier() != null && shipment.getAssignedCourier().equals(courier)) {
                shipmentsByCourier.add(shipment);
            }
        }
        return shipmentsByCourier;
    }

    public List<Shipment> findByType(ShipmentType type) {
        List<Shipment> shipmentsByType = new ArrayList<>();
        for (Shipment shipment : entities) {
            if (shipment.getType() != null && shipment.getType().equals(type)) {
                shipmentsByType.add(shipment);
            }
        }
        return shipmentsByType;
    }

    public List<Shipment> findByDateRange(LocalDateTime start, LocalDateTime end) {
        List<Shipment> shipmentsByDateRange = new ArrayList<>();
        for (Shipment shipment : entities) {
            if (shipment.getCreatedDate() != null && !shipment.getCreatedDate().isBefore(start) && !shipment.getCreatedDate().isAfter(end)) {
                shipmentsByDateRange.add(shipment);
            }
        }
        return shipmentsByDateRange;
    }

    public Collection<? extends Shipment> search(SearchCriteria criteria) {
        return null;
    }

    public long countByStatus(ShipmentStatus status) {
        long count = 0;
        for (Shipment shipment : entities) {
            if (shipment.getStatus() == status) {
                count++;
            }
        }
        return count;
    }
}
