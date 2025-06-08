package com.labpro.dto;

public class ParcelDTO {

    public double length;
    public double width;
    public double height;
    public double weight;
    public String itemType;

    public ParcelDTO(double length,
                     double width,
                     double height,
                     double weight,
                     String itemType) {
        this.length = length;
        this.width = width;
        this.height = height;
        this.weight = weight;
        this.itemType = itemType;
    }
}
