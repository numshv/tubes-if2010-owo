package com.labpro.dto;

import java.util.List;

import com.labpro.model.enums.ShipmentType;
import com.labpro.model.entity.CustomsInformation;

public class ShipmentDTO {

    public String destination;
    public ShipmentType type;
    public String senderName;
    public String senderPhone;
    public String recipientName;
    public String recipientPhone;
    public List<String> parcelIds;
    public String courierId;
    public CustomsInformation customInformation;
    public String shipmentCode;

    public ShipmentDTO(String destination,
                       ShipmentType type,
                       String senderName,
                       String senderPhone,
                       String recipientName,
                       String recipientPhone,
                       List<String> parcelIds,
                       String shipmentCode,
                       String courierId,
                       CustomsInformation customInformation) {
        this.destination = destination;
        this.type = type;
        this.senderName = senderName;
        this.senderPhone = senderPhone;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.parcelIds = parcelIds;
        this.shipmentCode = shipmentCode;
        this.courierId = courierId;
        this.customInformation = customInformation;
    }

    public ShipmentDTO(String destination,
                       ShipmentType type,
                       String senderName,
                       String senderPhone,
                       String recipientName,
                       String recipientPhone,
                       List<String> parcelIds,
                       String courierId,
                       CustomsInformation customInformation) {
        this.destination = destination;
        this.type = type;
        this.senderName = senderName;
        this.senderPhone = senderPhone;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.parcelIds = parcelIds;
        this.courierId = courierId;
        this.customInformation = customInformation;
    }
}
