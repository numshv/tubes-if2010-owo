package com.labpro.model.enums;

public enum ParcelStatus {

	REGISTERED,
	WAITING_CONFIRMATION,
	PROCESSING,
	WAITING_COURIER,
	SHIPPED,
	ARRIVED,
	FAILED;

	public fromShipmentStatus(ShipmentStatus shipmentStatus) {
		
		return null;
	}
}
