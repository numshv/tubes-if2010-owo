package com.labpro.model.entity;

import java.time.LocalDateTime;

import com.labpro.model.enums.ShipmentStatus;

public class StatusLog {

    private LocalDateTime timestamp;
    private ShipmentStatus status;
    private String message;
    private String updatedBy;

    public StatusLog() {
    }

    public StatusLog(LocalDateTime timestamp, ShipmentStatus status, String message, String updatedBy) {
		this.timestamp = timestamp;
		this.status = status;
		this.message = message;
		this.updatedBy = updatedBy;
    }

    public LocalDateTime getTimestamp() {
        return this.timestamp;
    }

    public ShipmentStatus getStatus() {
        return this.status;
    }

    public String getMessage() {
        return this.message;
    }

    public String getUpdatedBy() {
        return this.updatedBy;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
}
