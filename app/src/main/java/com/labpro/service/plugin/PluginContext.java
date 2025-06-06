package com.labpro.service.plugin;

import com.labpro.repository.CourierRepository;
import com.labpro.repository.ParcelRepository;
import com.labpro.repository.ShipmentRepository;


public class PluginContext {
    private final ShipmentRepository shipmentRepository;
    private final ParcelRepository parcelRepository;
    private final CourierRepository courierRepository;

    public PluginContext(ShipmentRepository shipmentRepository, ParcelRepository parcelRepository, CourierRepository courierRepository) {
        this.shipmentRepository = shipmentRepository;
        this.parcelRepository = parcelRepository;
        this.courierRepository = courierRepository;
    }

    public ShipmentRepository getShipmentRepository() {
        return shipmentRepository;
    }

    public ParcelRepository getParcelRepository() {
        return parcelRepository;
    }

    public CourierRepository getCourierRepository() {
        return courierRepository;
    }
}
