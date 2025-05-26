package com.labpro.model.entity;

import com.labpro.model.enums.ParcelStatus;
import com.labpro.model.base.Model;
import com.labpro.exception.ParcelException;

import java.util.Objects;
import java.util.UUID; 

public class Parcel implements Model {

    private String id;
    private Dimension3D dimensions;
    private double weight;
    private String itemType;
    private ParcelStatus status;
    private Shipment associatedShipment;

    public Parcel() {
        this.id = UUID.randomUUID().toString();
        this.status = ParcelStatus.REGISTERED;
    }

	public Parcel(Dimension3D dimensions, double weight, String itemType) {
		this.id = UUID.randomUUID().toString();
		this.dimensions = dimensions;
		this.weight = weight;
		this.itemType = itemType;
		this.status = ParcelStatus.REGISTERED;
		this.validate();
	}

	public void setAssociatedShipment(Shipment shipment) {
		if (shipment == null) {
			throw new IllegalArgumentException("Shipment cannot be null");
		}
		this.associatedShipment = shipment;
	}

	@Override
    public String getId() {
        return this.id;
    }

    public Dimension3D getDimensions() {
        return this.dimensions;
    }

    public double getWeight() {
        return this.weight;
    }

    public String getItemType() {
        return this.itemType;
    }

    public ParcelStatus getStatus() {
        return this.status;
    }

    public void updateStatus(ParcelStatus status) {
		if (status == null) {
			throw new IllegalArgumentException("Status cannot be null");
		}
		this.status = status;
	}

    public boolean isAssigned() {
        return this.associatedShipment != null;
    }

	@Override
    public void validate() {
        // TODO: Implementasi metode ini	
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Parcel parcel = (Parcel) o;
        return Objects.equals(id, parcel.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
