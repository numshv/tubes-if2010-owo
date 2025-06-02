package com.labpro.repository;

import com.labpro.model.entity.Shipment;


public class ShipmentSearcher <T extends Shipment> {
    private ShipmentRepository repository;

    public ShipmentSearcher() {
        this.repository = new ShipmentRepository();
    }

    public void setRepository(ShipmentRepository repository){
        this.repository = repository;
    }
}
