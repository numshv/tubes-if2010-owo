package com.labpro.model.entity;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.labpro.exception.ParcelException;
import com.labpro.model.base.Model;
import com.labpro.datastore.DataStore;
import com.labpro.model.enums.ParcelStatus; 

public class Parcel implements Model {

    private String id;
    private Dimension3D dimensions;
    private double weight;
    private String itemType;
    private ParcelStatus status;
    private String shipmentId;
    @JsonIgnore
    private Shipment associatedShipment;
    private static long parcelIdSequence = 0;

    public Parcel() {
        this.id = generateNextParcelId();
        this.status = ParcelStatus.REGISTERED;
    }

	public Parcel(Dimension3D dimensions, double weight, String itemType) throws ParcelException {
		this.id = generateNextParcelId();
		this.dimensions = dimensions;
		this.weight = weight;
		this.itemType = itemType;
		this.status = ParcelStatus.REGISTERED;
        this.shipmentId = "NULL";
		this.validate();
	}

    private static synchronized String generateNextParcelId() {
        parcelIdSequence++;
        String sequencePart = Long.toString(parcelIdSequence, 36).toUpperCase();
        
        if (parcelIdSequence > 2176782335L) { 
            throw new IllegalStateException("Shipment ID sequence has exceeded the 6-digit base-36 limit.");
        }
        String paddedSequence = String.format("%6s", sequencePart).replace(' ', '0');
        return "PC" + paddedSequence;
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

    public Shipment getAssociatedShipment() {
        return this.associatedShipment;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Parcel ID cannot be null or empty.");
        }
        this.id = id.trim();
    }


    public void setAssociatedShipment(Shipment shipment) {
        this.associatedShipment = shipment;
    }

<<<<<<< Updated upstream
=======
    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Parcel ID cannot be null or empty.");
        }
        this.id = id.trim();
    }


    public void setAssociatedShipment(Shipment shipment) {
        this.associatedShipment = shipment;
        this.shipmentId = shipment.id;
    }

    @Override
    public void initializeObject() {
        this.associatedShipment = DataStore.getInstance().getRepository(Shipment.class).findById(this.shipmentId).orElse(null);
    }

>>>>>>> Stashed changes
    public void updateStatus(ParcelStatus status) {
		if (status == null) {
			throw new IllegalArgumentException("Status cannot be null");
		}
		this.status = status;
	}

    public boolean isAssigned() {
        return this.status != ParcelStatus.UNREGISTERED;
    }

    public void setDimensions(Dimension3D dimensions) {
        if (dimensions == null) {
            throw new IllegalArgumentException("Parcel dimensions cannot be null.");
        }
        this.dimensions = dimensions;
    }

    public void setWeight(double weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Parcel weight must be greater than zero.");
        }
        this.weight = weight;
    }

    public void setItemType(String itemType) {
        if (itemType == null || itemType.trim().isEmpty()) {
            throw new IllegalArgumentException("Item type cannot be null or empty.");
        }
        this.itemType = itemType.trim();
    }

    public void setStatus(ParcelStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Parcel status cannot be null.");
        }
        this.status = status;
    }

	@Override
    public void validate() throws ParcelException {
        if (this.id == null || this.id.trim().isEmpty()) {
            throw new ParcelException("parcel ID cannot be null or empty");
        }

        if (this.dimensions == null) {
            throw new ParcelException("parcel dimensions cannot be null");
        }

        if (this.weight <= 0) {
            throw new ParcelException("Parcel weight must be greater than zero");
        }

        if (this.itemType == null || this.itemType.trim().isEmpty()) {
            throw new ParcelException("Item type cannot be null or empty");
        }

        if (this.status == null) {
            throw new ParcelException("Parcel status cannot be null");
        }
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
