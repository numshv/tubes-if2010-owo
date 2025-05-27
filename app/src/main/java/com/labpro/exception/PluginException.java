package com.labpro.exception;

public class PluginException extends LogisticsException {

    private static final String ERROR_CODE = "PLUGIN_ERROR";

    /**
     * Konstruktor untuk exception yang terjadi pada sistem plugin.
     * @param message Pesan error yang deskriptif.
     * @param cause Exception asli yang menjadi penyebab (untuk chain exception).
     */
    public PluginException(String message, Throwable cause) {
        // Memanggil super constructor untuk menyimpan message dan cause
        super(ERROR_CODE, message, cause);
    }
}