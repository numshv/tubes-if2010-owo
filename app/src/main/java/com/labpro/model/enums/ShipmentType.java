package com.labpro.model.enums;

public enum ShipmentType {

    DOMESTIC("Domestik"),
    INTERNATIONAL("Internasional");

    private final String displayName;

    ShipmentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}
