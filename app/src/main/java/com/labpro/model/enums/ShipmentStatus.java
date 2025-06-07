package com.labpro.model.enums;

public enum ShipmentStatus {

	WAITING_CONFIRMATION("Menunggu Konfirmasi"),
	PROCESSING("Diproses"),
	WAITING_COURIER("Menunggu Kurir"),
	SHIPPED("Dikirim"),
	ARRIVED("Tiba di Tujuan"),
	FAILED("Gagal");

	private final String displayName;

	ShipmentStatus(String displayName) {
		this.displayName = displayName;
	}

	public String getDisplayName() {
		return displayName;
	}

	public boolean canTransitionTo(ShipmentStatus newStatus) {
		ShipmentStatus currentStatus = this;
		if (newStatus == null) {
			return false;
		}
		if (currentStatus == WAITING_CONFIRMATION) {
			return newStatus == PROCESSING || 
				   newStatus == FAILED;
		} 
		if (currentStatus == PROCESSING) {
			return newStatus == WAITING_COURIER ||
				   newStatus == FAILED;
		} 
		if (currentStatus == WAITING_COURIER) {
			return newStatus == SHIPPED ||
				   newStatus == FAILED;
		} 
		if (currentStatus == SHIPPED) {
			return newStatus == ARRIVED || 
				   newStatus == FAILED;
		} 
		if (isTerminalStatus()) {
			return false;
		}
		return false;
	}

	public boolean isTerminalStatus() {
		ShipmentStatus currentStatus = this;
		if (currentStatus == ARRIVED || currentStatus == FAILED) {
			return true;
		}
		return false;
	}
}
