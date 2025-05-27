package com.labpro.exception;

public class DataStoreException extends LogisticsException {

    private static final String ERROR_CODE = "DATA_STORE_ERROR";

    public DataStoreException() {
        // TODO: Implementasi konstruktor default
        super();
        this.errorCode = ERROR_CODE;
        this.userMessage = "Terjadi kesalahan pada penyimpanan data.";
    }

    public DataStoreException(String message) {
        // TODO: Implementasi metode ini
        super();
        this.errorCode = ERROR_CODE;
        this.userMessage = message;
    }

    /**
     * Konstruktor untuk exception yang terjadi pada lapisan Data Store.
     * @param message Pesan error yang deskriptif.
     * @param cause Exception asli yang menjadi penyebab (misal: IOException).
     */
    public DataStoreException(String message, Throwable cause) {
        // TODO: Implementasi metode ini
        // Memanggil super constructor untuk menyimpan message dan cause
        super(ERROR_CODE, message, cause);
    }
}