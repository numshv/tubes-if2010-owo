package com.labpro.dto;

import java.util.List;

import com.labpro.model.enums.ShipmentType;

public class ShipmentDTO {

    public String destination;
    public ShipmentType type;
    public String senderName;
    public String senderPhone;
    public String recipientName;
    public String recipientPhone;
    public List<String> parcelIds;
    public String courierId;

    public ShipmentDTO(String destination,
                       ShipmentType type,
                       String senderName,
                       String senderPhone,
                       String recipientName,
                       String recipientPhone,
                       List<String> parcelIds,
                       String courierId) {
        this.destination = destination;
        this.type = type;
        this.senderName = senderName;
        this.senderPhone = senderPhone;
        this.recipientName = recipientName;
        this.recipientPhone = recipientPhone;
        this.parcelIds = parcelIds;
        this.courierId = courierId;
    }
}
