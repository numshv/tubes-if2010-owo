package com.labpro.model.enums;

public enum ParcelStatus {

	REGISTERED,
	WAITING_CONFIRMATION,
	PROCESSING,
	WAITING_COURIER,
	SHIPPED,
	ARRIVED,
	FAILED;

	public static ParcelStatus fromShipmentStatus(ShipmentStatus shipmentStatus) {
        if (shipmentStatus == null) {
            throw new IllegalArgumentException("shipmentStatus must not be null");
        }

        switch (shipmentStatus) {
            case WAITING_CONFIRMATION:
                return ParcelStatus.WAITING_CONFIRMATION;
            case PROCESSING:
                return ParcelStatus.PROCESSING;
            case WAITING_COURIER:
                return ParcelStatus.WAITING_COURIER;
            case SHIPPED:
                return ParcelStatus.SHIPPED;
            case ARRIVED:
                return ParcelStatus.ARRIVED;
            case FAILED:
                return ParcelStatus.FAILED;
            default:
                throw new IllegalArgumentException("unknown or not handled ShipmentStatus: " + shipmentStatus);
        }
	}
}
