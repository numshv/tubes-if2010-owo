package com.labpro.model.entity;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.labpro.exception.ShipmentException;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;

class DomesticShipmentTest {

    private DomesticShipment domesticShipment;
    private final String validDestination = "Jakarta";
    private final String validSenderName = "Sender Test";
    private final String validPhone = "081234567890";
    private final String validRecipientName = "Recipient Test";
    private final String validProvinceCode = "DKI";

    @BeforeEach
    void setUp() throws ShipmentException {
        // Reset sequence for consistent ID generation
        Shipment.initializeShipmentIdSequence(0);
        Shipment.initializeNoResiSequence(0);

        domesticShipment = new DomesticShipment(
            validDestination,
            validSenderName,
            validPhone,
            validRecipientName,
            validPhone,
            validProvinceCode
        );
    }

    @Test
    @DisplayName("DomesticShipment Constructor - Valid Data")
    void testDomesticShipmentConstructor_ValidData() {
        assertEquals(validDestination, domesticShipment.getDestination());
        assertEquals(validSenderName, domesticShipment.getSenderName());
        assertEquals(validPhone, domesticShipment.getSenderPhone());
        assertEquals(validRecipientName, domesticShipment.getRecipientName());
        assertEquals(validPhone, domesticShipment.getRecipientPhone());
        assertEquals(validProvinceCode, domesticShipment.getProvinceCode());
        assertEquals(ShipmentType.DOMESTIC, domesticShipment.getType(), "ShipmentType should be DOMESTIC.");
        assertEquals(ShipmentStatus.WAITING_CONFIRMATION, domesticShipment.getStatus());
        assertNotNull(domesticShipment.getId());
        assertTrue(domesticShipment.getNoResi() > 0);
    }

    @Test
    @DisplayName("Get and Set Province Code")
    void testGetSetProvinceCode() throws ShipmentException {
        String newProvinceCode = "JAB";
        domesticShipment.setProvinceCode(newProvinceCode);
        assertEquals(newProvinceCode, domesticShipment.getProvinceCode());
        assertDoesNotThrow(() -> domesticShipment.validate());
    }

    @Test
    @DisplayName("Set Province Code - Null")
    void testSetProvinceCode_Null() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            domesticShipment.setProvinceCode(null)
        );
        assertEquals("Province code cannot be set to null or empty.", exception.getMessage());
    }
    
    @Test
    @DisplayName("Set Province Code - Empty")
    void testSetProvinceCode_Empty() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            domesticShipment.setProvinceCode("   ")
        );
        assertEquals("Province code cannot be set to null or empty.", exception.getMessage());
    }

    @Test
    @DisplayName("Validation - Invalid Province Code (Too Short)")
    void testValidation_InvalidProvinceCode_TooShort() {
        ShipmentException exception = assertThrows(ShipmentException.class, () ->
            new DomesticShipment(validDestination, validSenderName, validPhone, validRecipientName, validPhone, "AB")
        );
        assertEquals("Province code must be exactly 3 uppercase letters.", exception.getUserMessage());
    }

    @Test
    @DisplayName("Validation - Invalid Province Code (Lowercase)")
    void testValidation_InvalidProvinceCode_Lowercase() {
        ShipmentException exception = assertThrows(ShipmentException.class, () ->
            new DomesticShipment(validDestination, validSenderName, validPhone, validRecipientName, validPhone, "jkt")
        );
        assertEquals("Province code must be exactly 3 uppercase letters.", exception.getUserMessage());
    }
    
    @Test
    @DisplayName("Validation - Invalid Province Code (Contains Number)")
    void testValidation_InvalidProvinceCode_ContainsNumber() {
        ShipmentException exception = assertThrows(ShipmentException.class, () ->
            new DomesticShipment(validDestination, validSenderName, validPhone, validRecipientName, validPhone, "DK1")
        );
        assertEquals("Province code must be exactly 3 uppercase letters.", exception.getUserMessage());
    }

    @Test
    @DisplayName("Validation - Ensure Type is DOMESTIC")
    void testValidation_TypeIsDomestic() {
        // Constructor sets type to DOMESTIC, so this inherently tests that
        assertDoesNotThrow(() -> domesticShipment.validate());
        assertEquals(ShipmentType.DOMESTIC, domesticShipment.getType());
    }
    
    @Test
    @DisplayName("Constructor - Null Province Code")
    void testConstructor_NullProvinceCode() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            new DomesticShipment(validDestination, validSenderName, validPhone, validRecipientName, validPhone, null)
        );
        assertEquals("Province code cannot be null or empty during DomesticShipment construction.", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor - Empty Province Code")
    void testConstructor_EmptyProvinceCode() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            new DomesticShipment(validDestination, validSenderName, validPhone, validRecipientName, validPhone, "   ")
        );
        assertEquals("Province code cannot be null or empty during DomesticShipment construction.", exception.getMessage());
    }
}