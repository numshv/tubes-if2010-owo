package com.labpro.model.entity;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.labpro.exception.ParcelException; // Import base exception
import com.labpro.exception.ShipmentException;
import com.labpro.model.enums.ParcelStatus;
import com.labpro.model.enums.ShipmentType;

class DummyShipmentForParcelTest extends Shipment { // Rename for clarity
    public DummyShipmentForParcelTest(String destination, String senderName, String senderPhone, String recipientName, String recipientPhone, ShipmentType type) throws ShipmentException {
        super(destination, senderName, senderPhone, recipientName, recipientPhone);
        this.setType(type);
        this.parcels = new ArrayList<>(); 
        this.statusLogs = new ArrayList<>();
    }

    @Override
    public void initializeObject() {
        // Implementasi bisa dibiarkan kosong jika tidak ada yang perlu diinisialisasi.
        // Yang penting metode ini ada untuk memenuhi "kontrak" dari interface Model.
    }
}


public class ParcelTest {

    private Parcel parcel;
    private Dimension3D validDimensions;

    @BeforeEach
    void setUp() throws ParcelException {
        validDimensions = new Dimension3D(10, 20, 5);
        parcel = new Parcel(validDimensions, 2.5, "Electronics");
    }

    @Test
    @DisplayName("Parcel Constructor Initialization")
    void testParcelConstructor() {
        assertNotNull(parcel.getId(), "Parcel ID should be generated and not null");
        assertTrue(parcel.getId().length() > 0, "Parcel ID should not be empty");
        assertEquals(validDimensions, parcel.getDimensions());
        assertEquals(2.5, parcel.getWeight());
        assertEquals("Electronics", parcel.getItemType());
        assertEquals(ParcelStatus.REGISTERED, parcel.getStatus(), "Default status should be REGISTERED");
        assertFalse(parcel.isAssigned(), "New parcel should not be assigned to a shipment");
        assertNull(parcel.getAssociatedShipment(), "Associated shipment should be null initially");
    }

    @Test
    @DisplayName("Parcel Constructor - Invalid Dimension3D (length 0)")
    void testParcelConstructor_InvalidDimension3D_lengthZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new Dimension3D(0, 10, 10);
        });
        assertEquals("length, width, and height must be greater than zero", exception.getMessage());
    }
    
    @Test
    @DisplayName("Parcel Constructor - Invalid Dimension3D (width 0)")
    void testParcelConstructor_InvalidDimension3D_widthZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new Dimension3D(10, 0, 10);
        });
        assertEquals("length, width, and height must be greater than zero", exception.getMessage());
    }

    @Test
    @DisplayName("Parcel Constructor - Invalid Dimension3D (height 0)")
    void testParcelConstructor_InvalidDimension3D_heightZero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new Dimension3D(10, 10, 0);
        });
        assertEquals("length, width, and height must be greater than zero", exception.getMessage());
    }


    @Test
    @DisplayName("Parcel Constructor - Invalid Weight (zero)")
    void testParcelConstructor_InvalidWeight_Zero() {
        ParcelException exception = assertThrows(ParcelException.class, () -> { // Typed exception
            new Parcel(validDimensions, 0, "Gadget");
        });
        assertEquals("Parcel weight must be greater than zero", exception.getUserMessage()); // Use getUserMessage()
    }
    
    @Test
    @DisplayName("Parcel Constructor - Invalid Weight (negative)")
    void testParcelConstructor_InvalidWeight_Negative() {
        ParcelException exception = assertThrows(ParcelException.class, () -> { // Typed exception
            new Parcel(validDimensions, -1.0, "Gadget");
        });
        assertEquals("Parcel weight must be greater than zero", exception.getUserMessage()); // Use getUserMessage()
    }
    
    @Test
    @DisplayName("Parcel Constructor - Null Item Type")
    void testParcelConstructor_NullItemType() {
        ParcelException exception = assertThrows(ParcelException.class, () -> { // Typed exception
            new Parcel(validDimensions, 1.0, null);
        });
        assertEquals("Item type cannot be null or empty", exception.getUserMessage()); // Use getUserMessage()
    }

    @Test
    @DisplayName("Parcel Constructor - Empty Item Type")
    void testParcelConstructor_EmptyItemType() {
        ParcelException exception = assertThrows(ParcelException.class, () -> { // Typed exception
            new Parcel(validDimensions, 1.0, "   ");
        });
         assertEquals("Item type cannot be null or empty", exception.getUserMessage()); // Use getUserMessage()
    }

    @Test
    @DisplayName("Parcel Constructor - Null Dimensions")
    void testParcelConstructor_NullDimensions() {
        ParcelException exception = assertThrows(ParcelException.class, () -> { // Typed exception
            new Parcel(null, 1.0, "Gadget");
        });
        assertEquals("parcel dimensions cannot be null", exception.getUserMessage()); // Use getUserMessage()
    }


    @Test
    @DisplayName("Test Update Parcel Status")
    void testUpdateStatus() {
        parcel.updateStatus(ParcelStatus.UNREGISTERED);
        assertEquals(ParcelStatus.UNREGISTERED, parcel.getStatus());
        
        parcel.updateStatus(ParcelStatus.REGISTERED);
        assertEquals(ParcelStatus.REGISTERED, parcel.getStatus());
    }
    
    @Test
    @DisplayName("Test Update Parcel Status - Null Status")
    void testUpdateStatus_Null() {
         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            parcel.updateStatus(null);
        });
        assertEquals("Status cannot be null", exception.getMessage()); // getMessage() is fine for IllegalArgumentException
    }


    @Test
    @DisplayName("Test Set Associated Shipment")
    void testSetAssociatedShipment() throws ShipmentException {
        DummyShipmentForParcelTest dummyShipment = new DummyShipmentForParcelTest("Dest", "Sender", "08111222333", "Recip", "08222333444", ShipmentType.DOMESTIC);
        
        assertDoesNotThrow(() -> parcel.setAssociatedShipment(dummyShipment)); // Ensure no exception
        assertTrue(parcel.isAssigned());
        assertEquals(dummyShipment, parcel.getAssociatedShipment());
    }
    
    @Test
    @DisplayName("Test Set Associated Shipment - Null Shipment (Disassociation)") // Test name and logic updated
    void testSetAssociatedShipment_NullDisassociation() {
         assertDoesNotThrow(() -> { // Expect no exception to be thrown
            parcel.setAssociatedShipment(null);
        });
         assertNull(parcel.getAssociatedShipment(), "Associated shipment should be null after disassociation.");
         assertFalse(parcel.isAssigned(), "Parcel should not be assigned after disassociation.");
    }


    @Test
    @DisplayName("Parcel Validation - Valid Case")
    void testParcelValidation_Valid() {
        assertDoesNotThrow(() -> parcel.validate());
    }


    @Test
    @DisplayName("Set Dimensions - Null")
    void testSetDimensions_Null() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            parcel.setDimensions(null);
        });
        assertEquals("Parcel dimensions cannot be null.", exception.getMessage()); // getMessage() is fine for IAE
    }

    @Test
    @DisplayName("Set Weight - Invalid (zero)")
    void testSetWeight_Zero() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            parcel.setWeight(0);
        });
        assertEquals("Parcel weight must be greater than zero.", exception.getMessage()); // getMessage() is fine for IAE
    }
    
    @Test
    @DisplayName("Set Weight - Invalid (negative)")
    void testSetWeight_Negative() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            parcel.setWeight(-2.0);
        });
        assertEquals("Parcel weight must be greater than zero.", exception.getMessage()); // getMessage() is fine for IAE
    }

    @Test
    @DisplayName("Set Item Type - Null")
    void testSetItemType_Null() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            parcel.setItemType(null);
        });
        assertEquals("Item type cannot be null or empty.", exception.getMessage()); // getMessage() is fine for IAE
    }

    @Test
    @DisplayName("Set Item Type - Empty")
    void testSetItemType_Empty() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            parcel.setItemType("  ");
        });
        assertEquals("Item type cannot be null or empty.", exception.getMessage()); // getMessage() is fine for IAE
    }
    
    @Test
    @DisplayName("Set Status - Null")
    void testSetStatus_Null() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            parcel.setStatus(null);
        });
        assertEquals("Parcel status cannot be null.", exception.getMessage()); // getMessage() is fine for IAE
    }
}