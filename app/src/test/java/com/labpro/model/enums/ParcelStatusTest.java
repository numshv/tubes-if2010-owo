package com.labpro.model.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ParcelStatusTest {

    @Test
    @DisplayName("Test ParcelStatus Enum Values")
    void testEnumValues() {
        // Memastikan semua nilai enum yang diharapkan ada dan hanya itu
        assertNotNull(ParcelStatus.valueOf("UNREGISTERED"));
        assertNotNull(ParcelStatus.valueOf("REGISTERED"));
        assertNotNull(ParcelStatus.valueOf("WAITING_COURIER"));
        assertNotNull(ParcelStatus.valueOf("SHIPPED"));
        assertNotNull(ParcelStatus.valueOf("ARRIVED"));
        assertNotNull(ParcelStatus.valueOf("FAILED"));

        // Memastikan jumlah total enum sesuai
        assertEquals(6, ParcelStatus.values().length);
    }

    @Test
    @DisplayName("Test ParcelStatus toString (Optional but good practice)")
    void testEnumToString() {
        assertEquals("UNREGISTERED", ParcelStatus.UNREGISTERED.toString());
        assertEquals("REGISTERED", ParcelStatus.REGISTERED.toString());
        assertEquals("WAITING_COURIER", ParcelStatus.WAITING_COURIER.toString());
        assertEquals("SHIPPED", ParcelStatus.SHIPPED.toString());
        assertEquals("ARRIVED", ParcelStatus.ARRIVED.toString());
        assertEquals("FAILED", ParcelStatus.FAILED.toString());
    }
}