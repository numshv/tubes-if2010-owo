//package com.labpro.model.entity;
//
//import com.labpro.exception.ShipmentException;
//import com.labpro.model.enums.*;
//
//public class DomesticShipment extends Shipment {
//
//    private String provinceCode;
//
//    public DomesticShipment(String destination,
//					   	ShipmentType type,
//						String senderName,
//						String senderPhone,
//						String recipientName,
//						String recipientPhone,
//						String provinceCode) throws ShipmentException   {
//		super(destination, type, senderName, senderPhone, recipientName, recipientPhone);
//		this.provinceCode = provinceCode;
//
//	}
//
//    public String getProvinceCode() {
//        return this.provinceCode;
//    }
//
//    public int calculateShippingCost() {
//        // TODO: Implementasi metode ini
//        return -1;
//    }
//
//	@Override
//	public void validate() throws ShipmentException {
//		if (this.provinceCode == null || this.provinceCode.isEmpty()) {
//			throw new ShipmentException("Province code cannot be null or empty.");
//		}
//		if (!this.provinceCode.matches("^[A-Z]{3}$")) {
//			throw new ShipmentException("Province code must be exactly 3 uppercase letters.");
//		}
//	}
//}
