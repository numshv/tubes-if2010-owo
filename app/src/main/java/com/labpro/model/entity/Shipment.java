package com.labpro.model.entity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

import com.labpro.exception.ParcelException;
import com.labpro.exception.ShipmentException;
import com.labpro.model.base.*;
import com.labpro.model.enums.*;

public abstract class Shipment implements Model {

    protected String id;
    protected String destination;
    protected int noResi;
    protected ShipmentType type;
    protected ShipmentStatus status;
    protected LocalDateTime createdDate;
    protected LocalDateTime updatedDate;
    protected String senderName;
    protected String senderPhone;
    protected String recipientName;
    protected String recipientPhone;
    protected List<Parcel> parcels;
    protected Courier assignedCourier;
    protected List<StatusLog> statusLogs;

	protected Shipment() {
		this.id = UUID.randomUUID().toString();
		this.status = ShipmentStatus.WAITING_CONFIRMATION;
		this.createdDate = LocalDateTime.now();
		this.updatedDate = LocalDateTime.now();
		this.parcels = new ArrayList<>();
		this.statusLogs = new ArrayList<>();
	}

	protected Shipment(	String destination, 
						String senderName, 
						String senderPhone, 
						String recipientName, 
						String recipientPhone) throws ShipmentException {
		this();
		this.destination = destination;
		this.senderName = senderName;
		this.senderPhone = senderPhone;
		this.recipientName = recipientName;
		this.recipientPhone = recipientPhone;
		this.validate();
	}

	@Override
    public String getId() {
        return this.id;
    }

    public String getDestination() {
        return this.destination;
    }

    public ShipmentType getType() {
		return this.type;
	}    public ShipmentStatus getStatus() {
        return this.status;
    }

    public int getNoResi() {
        return this.noResi;
    }

    public LocalDateTime getCreatedDate() {
        return this.createdDate;
    }

    public LocalDateTime getUpdatedDate() {
        return this.updatedDate;
    }

    public String getSenderName() {
        return this.senderName;
    }

    public String getSenderPhone() {
        return this.senderPhone;
    }

    public String getRecipientName() {
        return this.recipientName;
    }

    public String getRecipientPhone() {
        return this.recipientPhone;
    }

    public List<Parcel> getParcels() {
        return this.parcels;
    }

    public Courier getAssignedCourier() {
        return this.assignedCourier;
    }

    public List<StatusLog> getStatusLogs() {
        return this.statusLogs;
    }

    public void updateStatus(ShipmentStatus status, String message) {
		if (status == null || !canTransitionTo(status)) {
			throw new IllegalArgumentException("Invalid status transition");
		}
		this.status = status;
		StatusLog log = new StatusLog(LocalDateTime.now(), status, message, this.assignedCourier.getName());
		this.statusLogs.add(log);
		this.updatedDate = LocalDateTime.now();
	}

    public void addParcel(Parcel parcel) {
		if (parcel == null) {
			throw new IllegalArgumentException("parcel cannot be null");
		}
		if (parcels == null) {
			parcels = new ArrayList<>();
		}
		parcels.add(parcel);
		parcel.setAssociatedShipment(this);
	}

    public void removeParcel(Parcel parcel) {
		if (parcel == null || parcels == null || !parcels.contains(parcel)) {
			throw new IllegalArgumentException("Parcel not found in this shipment");
		}
		parcels.remove(parcel);
		parcel.setAssociatedShipment(null);
	}

    public void assignCourier(Courier courier) {
		if (courier == null) {
			throw new IllegalArgumentException("Courier cannot be null");
		}
		this.assignedCourier = courier;
	}

    public boolean canTransitionTo(ShipmentStatus newStatus) {
		return this.status.canTransitionTo(newStatus);
	}

    public void validate() throws ShipmentException {
        if (this.id == null || this.id.trim().isEmpty()) {
            throw new ShipmentException("Shipment ID cannot be null or empty.");
        }
        if (this.shipmentTrackingNumber == null || this.shipmentTrackingNumber.trim().isEmpty()) {
            throw new ShipmentException("Shipment tracking number (No Resi) cannot be null or empty.");
        }
        if (this.destination == null || this.destination.trim().isEmpty()) {
            throw new ShipmentException("Destination cannot be null or empty.");
        }
        if (this.type == null) {
            throw new ShipmentException("Shipment type cannot be null.");
        }
        if (this.status == null) {
            throw new ShipmentException("Shipment status cannot be null.");
        }
        if (this.createdDate == null) {
            throw new ShipmentException("Creation date cannot be null.");
        }
        if (this.updatedDate == null) {
            throw new ShipmentException("Update date cannot be null.");
        }

        if (this.senderName == null || this.senderName.trim().isEmpty()) {
            throw new ShipmentException("Sender name cannot be null or empty.");
        }
        if (this.senderName.trim().length() < 3) {
            throw new ShipmentException("Sender name must be at least 3 characters long.");
        }

        if (this.senderPhone == null || this.senderPhone.trim().isEmpty()) {
            throw new ShipmentException("Sender phone number cannot be null or empty.");
        }
        if (!PHONE_PATTERN.matcher(this.senderPhone.trim()).matches()) {
            throw new ShipmentException("Sender phone number must be 10-15 digits.");
        }

        if (this.recipientName == null || this.recipientName.trim().isEmpty()) {
            throw new ShipmentException("Recipient name cannot be null or empty.");
        }
        if (this.recipientName.trim().length() < 3) {
            throw new ShipmentException("Recipient name must be at least 3 characters long.");
        }

        if (this.recipientPhone == null || this.recipientPhone.trim().isEmpty()) {
            throw new ShipmentException("Recipient phone number cannot be null or empty.");
        }
        if (!PHONE_PATTERN.matcher(this.recipientPhone.trim()).matches()) {
            throw new ShipmentException("Recipient phone number must be 10-15 digits.");
        }

        if (this.parcels == null) {
            throw new ShipmentException("Parcel list cannot be null (can be empty).");
        }
        for (Parcel parcel : this.parcels) {
            if (parcel == null) {
                throw new ShipmentException("Shipment contains a null parcel entry.");
            }
            try {
                parcel.validate();
            } catch (ParcelException e) {
                throw new ShipmentException("Shipment contains an invalid parcel (ID: " + parcel.getId() + "): " + e.getMessage(), e);
            }
        }

        if (this.statusLogs == null) {
            throw new ShipmentException("Status log list cannot be null (can be empty).");
        }
    }

	@Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Shipment shipment = (Shipment) o;
        return Objects.equals(id, shipment.id);
    }

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}
}
