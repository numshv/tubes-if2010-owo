package com.labpro.exception;

public class NotFoundException extends LogisticsException {

    private static final String ERROR_CODE = "RESOURCE_NOT_FOUND";

    /**
     * Konstruktor untuk exception ketika resource tidak ditemukan.
     * @param resourceName Nama resource yang dicari (misal: "Courier", "Shipment").
     * @param resourceId ID dari resource yang tidak ditemukan.
     */
    public NotFoundException(String resourceName, String resourceId) {
        super();
        this.errorCode = ERROR_CODE;
        this.userMessage = String.format("%s dengan ID '%s' tidak ditemukan.", resourceName, resourceId);
    }
}