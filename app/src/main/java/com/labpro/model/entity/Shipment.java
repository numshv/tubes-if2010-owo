//package com.labpro.model.entity;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.ArrayList;
//import java.util.Objects;
//import java.util.UUID;
//
//import com.labpro.exception.ShipmentException;
//import com.labpro.model.base.*;
//import com.labpro.model.enums.*;
//
//public abstract class Shipment implements Model {
//
//    protected String id;
//    protected String destination;
//    protected ShipmentType type;
//    protected ShipmentStatus status;
//    protected LocalDateTime createdDate;
//    protected LocalDateTime updatedDate;
//    protected String senderName;
//    protected String senderPhone;
//    protected String recipientName;
//    protected String recipientPhone;
//    protected List<Parcel> parcels;
//    protected Courier assignedCourier;
//    protected List<StatusLog> statusLogs;
//
//	protected Shipment() {
//		this.id = UUID.randomUUID().toString();
//		this.status = ShipmentStatus.WAITING_CONFIRMATION;
//		this.createdDate = LocalDateTime.now();
//		this.updatedDate = LocalDateTime.now();
//		this.parcels = new ArrayList<>();
//		this.statusLogs = new ArrayList<>();
//	}
//
//	protected Shipment(	String destination,
//					   	ShipmentType type,
//						String senderName,
//						String senderPhone,
//						String recipientName,
//						String recipientPhone) throws ShipmentException {
//		this();
//		this.destination = destination;
//		this.type = type;
//		this.senderName = senderName;
//		this.senderPhone = senderPhone;
//		this.recipientName = recipientName;
//		this.recipientPhone = recipientPhone;
//		this.validate();
//	}
//
//	@Override
//    public String getId() {
//        return this.id;
//    }
//
//    public String getDestination() {
//        return this.destination;
//    }
//
//    public ShipmentType getType() {
//		return this.type;
//	}
//
//    public ShipmentStatus getStatus() {
//		return this.status;
//	}
//
//    public void updateStatus(ShipmentStatus status, String message) {
//		if (status == null || !canTransitionTo(status)) {
//			throw new IllegalArgumentException("Invalid status transition");
//		}
//		this.status = status;
//		StatusLog log = new StatusLog(LocalDateTime.now(), status, message, this.assignedCourier.getName());
//		this.statusLogs.add(log);
//		this.updatedDate = LocalDateTime.now();
//	}
//
//    public void addParcel(Parcel parcel) {
//		if (parcel == null) {
//			throw new IllegalArgumentException("parcel cannot be null");
//		}
//		if (parcels == null) {
//			parcels = new ArrayList<>();
//		}
//		parcels.add(parcel);
//		parcel.setAssociatedShipment(this);
//	}
//
//    public void removeParcel(Parcel parcel) {
//		if (parcel == null || parcels == null || !parcels.contains(parcel)) {
//			throw new IllegalArgumentException("Parcel not found in this shipment");
//		}
//		parcels.remove(parcel);
//		parcel.setAssociatedShipment(null);
//	}
//
//    public void assignCourier(Courier courier) {
//		if (courier == null) {
//			throw new IllegalArgumentException("Courier cannot be null");
//		}
//		this.assignedCourier = courier;
//	}
//
//    public boolean canTransitionTo(ShipmentStatus newStatus) {
//		return this.status.canTransitionTo(newStatus);
//	}
//
//	@Override
//    public abstract void validate() throws ShipmentException;
//
//	@Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (o == null || getClass() != o.getClass()) return false;
//        Shipment shipment = (Shipment) o;
//        return Objects.equals(id, shipment.id);
//    }
//
//	@Override
//	public int hashCode() {
//		return Objects.hash(id);
//	}
//}
