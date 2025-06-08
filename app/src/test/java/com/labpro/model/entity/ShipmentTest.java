package com.labpro.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;   

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals; 
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail; 
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.labpro.exception.CourierException;
import com.labpro.exception.LogisticsException; 
import com.labpro.exception.ParcelException;
import com.labpro.exception.ShipmentException;
import com.labpro.model.enums.Gender;
import com.labpro.model.enums.ShipmentStatus;
import com.labpro.model.enums.ShipmentType;
// import java.util.ArrayList; // Tidak digunakan secara eksplisit di sini lagi

public class ShipmentTest {

    // Definisikan ConcreteShipment sebagai static nested class di dalam ShipmentTest
    static class ConcreteShipment extends Shipment {
        public ConcreteShipment(String destination, String senderName, String senderPhone, String recipientName, String recipientPhone, ShipmentType type) throws ShipmentException {
            super(destination, senderName, senderPhone, recipientName, recipientPhone);
            this.setType(type); 
            // Anda mungkin ingin memanggil validate() di sini jika diperlukan untuk konsistensi
            // this.validate(); 
            // Namun, jika test secara eksplisit memanggil validate, mungkin tidak perlu di sini.
        }

        @Override
        public void initializeObject() {
            // Implementasi bisa dibiarkan kosong jika tidak ada yang perlu diinisialisasi.
            // Yang penting metode ini ada untuk memenuhi "kontrak" dari interface Model.
        }
        // Jika Shipment.validate() adalah abstract di versi Anda, Anda perlu implementasi di sini,
        // tapi berdasarkan kode Shipment.java Anda, ia sudah memiliki implementasi dasar.
    }

    private ConcreteShipment shipment1;
    private final String validPhone = "081234567890"; 

    @BeforeEach
    void setUp() throws ShipmentException {
        Shipment.initializeShipmentIdSequence(0);
        Shipment.initializeNoResiSequence(0);

        shipment1 = new ConcreteShipment(
            "Test Destination", "Sender Test", validPhone,
            "Recipient Test", validPhone, ShipmentType.DOMESTIC
        );
    }

    @Test
    @DisplayName("Test Shipment ID and NoResi Generation")
    void testShipmentIdAndNoResiGeneration() {
        assertNotNull(shipment1.getId());
        assertTrue(shipment1.getId().matches("^SH[0-9A-Z]{6}$"), "Shipment ID format should be SHXXXXXX. Got: " + shipment1.getId());
        assertTrue(shipment1.getNoResi() > 0, "NoResi should be positive. Got: " + shipment1.getNoResi());

        ConcreteShipment shipment2 = null;
        try {
            shipment2 = new ConcreteShipment("Dest2", "Sender2", "081234567891", "Recip2", "081234567892", ShipmentType.INTERNATIONAL);
        } catch (ShipmentException e) {
            fail("Shipment creation failed: " + (e instanceof LogisticsException ? ((LogisticsException)e).getUserMessage() : e.getMessage()));
        }
        assertNotNull(shipment2.getId());
        assertTrue(shipment2.getNoResi() > 0);
        assertNotEquals(shipment1.getId(), shipment2.getId(), "Shipment IDs should be unique");
        assertNotEquals(shipment1.getNoResi(), shipment2.getNoResi(), "NoResi should be unique");
    }

    @Test
    @DisplayName("Test Shipment Constructor Initialization")
    void testShipmentConstructor() {
        assertEquals("Test Destination", shipment1.getDestination());
        assertEquals("Sender Test", shipment1.getSenderName());
        assertEquals(validPhone, shipment1.getSenderPhone());
        assertEquals("Recipient Test", shipment1.getRecipientName());
        assertEquals(validPhone, shipment1.getRecipientPhone());
        assertEquals(ShipmentStatus.WAITING_CONFIRMATION, shipment1.getStatus());
        assertEquals(ShipmentType.DOMESTIC, shipment1.getType());
        assertNotNull(shipment1.getCreatedDate());
        assertNotNull(shipment1.getUpdatedDate());
        assertNotNull(shipment1.getParcels());
        assertTrue(shipment1.getParcels().isEmpty());
        assertNotNull(shipment1.getStatusLogs());
        assertTrue(shipment1.getStatusLogs().isEmpty());
    }

    @Test
    @DisplayName("Test Add and Remove Parcel")
    void testAddRemoveParcel() throws ParcelException, IllegalArgumentException { 
        Dimension3D dim = new Dimension3D(10,10,10);
        Parcel parcel1 = new Parcel(dim, 1, "Electronics");
        Parcel parcel2 = new Parcel(dim, 0.5, "Books");

        shipment1.addParcel(parcel1);
        assertEquals(1, shipment1.getParcels().size());
        assertTrue(shipment1.getParcels().contains(parcel1));
        assertEquals(shipment1, parcel1.getAssociatedShipment());

        shipment1.addParcel(parcel2);
        assertEquals(2, shipment1.getParcels().size());

        shipment1.removeParcel(parcel1);
        assertEquals(1, shipment1.getParcels().size());
        assertFalse(shipment1.getParcels().contains(parcel1));
        assertNull(parcel1.getAssociatedShipment());

        IllegalArgumentException exNonExisting = assertThrows(IllegalArgumentException.class, () -> {
            shipment1.removeParcel(parcel1); 
        });
        assertEquals("Parcel not found in this shipment or parcel is null", exNonExisting.getMessage());
        
        IllegalArgumentException exNull = assertThrows(IllegalArgumentException.class, () -> {
            shipment1.removeParcel(null);
        });
        assertEquals("Parcel not found in this shipment or parcel is null", exNull.getMessage());
    }
    
    @Test
    @DisplayName("Test Add Null Parcel")
    void testAddNullParcel() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            shipment1.addParcel(null);
        });
        assertEquals("Parcel cannot be null", exception.getMessage());
    }


    @Test
    @DisplayName("Test Update Status - Valid Transition with Courier")
    void testUpdateStatus_Valid_WithCourier() throws CourierException { 
        Courier courier = new Courier("Test Courier", Gender.MALE, LocalDate.now().minusYears(20), "path/to/photo.jpg", "08123456789");
        shipment1.assignCourier(courier);
        
        LocalDateTime beforeUpdate = shipment1.getUpdatedDate();
        assertDoesNotThrow(() -> shipment1.updateStatus(ShipmentStatus.PROCESSING, "Order confirmed"));
        assertEquals(ShipmentStatus.PROCESSING, shipment1.getStatus());
        assertEquals(1, shipment1.getStatusLogs().size()); 
        StatusLog log = shipment1.getStatusLogs().get(0);
        assertEquals(ShipmentStatus.PROCESSING, log.getStatus());
        assertEquals("Order confirmed", log.getMessage());
        assertEquals(courier.getName(), log.getUpdatedBy()); 
        assertTrue(shipment1.getUpdatedDate().isAfter(beforeUpdate) || shipment1.getUpdatedDate().isEqual(beforeUpdate)); 
    }
    
    @Test
    @DisplayName("Test Update Status - Valid Transition No Courier")
    void testUpdateStatus_Valid_NoCourier() {
        LocalDateTime beforeUpdate = shipment1.getUpdatedDate();
        assertDoesNotThrow(() -> shipment1.updateStatus(ShipmentStatus.PROCESSING, "Order confirmed by system"));
        assertEquals(ShipmentStatus.PROCESSING, shipment1.getStatus());
        assertEquals(1, shipment1.getStatusLogs().size());
        StatusLog log = shipment1.getStatusLogs().get(0);
        assertEquals(ShipmentStatus.PROCESSING, log.getStatus());
        assertEquals("Order confirmed by system", log.getMessage());
        assertEquals("SYSTEM", log.getUpdatedBy()); 
        assertTrue(shipment1.getUpdatedDate().isAfter(beforeUpdate) || shipment1.getUpdatedDate().isEqual(beforeUpdate));
    }


    @Test
    @DisplayName("Test Update Status - Invalid Transition")
    void testUpdateStatus_Invalid() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            shipment1.updateStatus(ShipmentStatus.ARRIVED, "Skipped steps");
        });
        assertEquals("Invalid status transition from " + ShipmentStatus.WAITING_CONFIRMATION + " to " + ShipmentStatus.ARRIVED, exception.getMessage());
    }
    
    @Test
    @DisplayName("Test Update Status - Null New Status")
    void testUpdateStatus_NullStatus() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            shipment1.updateStatus(null, "Null status update");
        });
         assertEquals("Invalid status transition from " + shipment1.getStatus() + " to null", exception.getMessage());
    }


    @Test
    @DisplayName("Test Assign Courier")
    void testAssignCourier() throws CourierException {
        Courier courier = new Courier("Courier Budi", Gender.MALE, LocalDate.now().minusYears(25), "photo.png", "08123456789");
        shipment1.assignCourier(courier);
        assertEquals(courier, shipment1.getAssignedCourier());

        shipment1.assignCourier(null); 
        assertNull(shipment1.getAssignedCourier());
    }

    @Test
    @DisplayName("Test Shipment Validation - Valid Case")
    void testShipmentValidation_Valid() {
        assertDoesNotThrow(() -> shipment1.validate());
    }

    @Test
    @DisplayName("Test Shipment Validation - Invalid Sender Phone (too short)")
    void testShipmentValidation_InvalidSenderPhone_Short() throws ShipmentException {
        ConcreteShipment invalidShipment = new ConcreteShipment(
            "Test Dest", "Valid Sender", "123", 
            "Valid Recipient", validPhone, ShipmentType.DOMESTIC
        );
        ShipmentException exception = assertThrows(ShipmentException.class, invalidShipment::validate);
        assertEquals("Sender phone number must be 10-15 digits and contain only numbers.", exception.getUserMessage()); // Gunakan getUserMessage()
    }
    
    @Test
    @DisplayName("Test Shipment Validation - Invalid Sender Phone (non-numeric)")
    void testShipmentValidation_InvalidSenderPhone_NonNumeric() throws ShipmentException {
        ConcreteShipment invalidShipment = new ConcreteShipment(
            "Test Dest", "Valid Sender", "0812abcde", 
            "Valid Recipient", validPhone, ShipmentType.DOMESTIC
        );
        ShipmentException exception = assertThrows(ShipmentException.class, invalidShipment::validate);
        assertEquals("Sender phone number must be 10-15 digits and contain only numbers.", exception.getUserMessage()); // Gunakan getUserMessage()
    }


    @Test
    @DisplayName("Test Shipment Validation - Invalid Recipient Phone")
    void testShipmentValidation_InvalidRecipientPhone() throws ShipmentException {
        ConcreteShipment invalidShipment = new ConcreteShipment(
            "Test Dest", "Valid Sender", validPhone,
            "Valid Recipient", "abc", ShipmentType.DOMESTIC 
        );
        ShipmentException exception = assertThrows(ShipmentException.class, invalidShipment::validate);
        assertEquals("Recipient phone number must be 10-15 digits and contain only numbers.", exception.getUserMessage()); // Gunakan getUserMessage()
    }
    
    @Test
    @DisplayName("Test Shipment Validation - Null Type")
    void testShipmentValidation_NullType() throws ShipmentException {
        // Untuk menguji ini, kita perlu cara membuat Shipment dimana type nya null sebelum validate dipanggil.
        // Kelas UntypedShipment di bawah ini adalah helper lokal untuk tes ini.
        class UntypedShipment extends Shipment {
            public UntypedShipment(String dest, String sName, String sPhone, String rName, String rPhone) throws ShipmentException {
                super(dest,sName,sPhone,rName,rPhone);
                // this.type tidak diset secara eksplisit, jadi akan null
            }

            @Override
            public void initializeObject() {
                // Implementasi bisa dibiarkan kosong jika tidak ada yang perlu diinisialisasi.
                // Yang penting metode ini ada untuk memenuhi "kontrak" dari interface Model.
            }
        }
        UntypedShipment untyped = new UntypedShipment("Dest", "Sender", validPhone, "Recip", validPhone);
        ShipmentException exception = assertThrows(ShipmentException.class, untyped::validate);
        assertEquals("Shipment type cannot be null.", exception.getUserMessage()); // Gunakan getUserMessage()
    }

    @Test
    @DisplayName("Test Shipment Validation - Empty Destination")
    void testShipmentValidation_EmptyDestination() throws ShipmentException {
        ConcreteShipment shipment = new ConcreteShipment("", "Sender", validPhone, "Recipient", validPhone, ShipmentType.DOMESTIC);
        ShipmentException exception = assertThrows(ShipmentException.class, shipment::validate);
        assertEquals("Destination cannot be null or empty.", exception.getUserMessage()); // Gunakan getUserMessage()
    }
    
    @Test
    @DisplayName("Test Shipment Validation - Invalid Parcel in List")
    void testShipmentValidation_InvalidParcel() throws ParcelException, ShipmentException {
        ConcreteShipment shipmentWithProblematicParcel = new ConcreteShipment("Dest", "Sender", validPhone, "Recip", validPhone, ShipmentType.DOMESTIC);
        
        Parcel parcelGagalValidasi = new Parcel(); 
        parcelGagalValidasi.setDimensions(new Dimension3D(1,1,1)); 
        parcelGagalValidasi.setWeight(1); 
        // itemType akan null karena Parcel() constructor tidak mengisinya, yang akan menyebabkan ParcelException saat parcelGagalValidasi.validate()

        shipmentWithProblematicParcel.addParcel(parcelGagalValidasi);

        ShipmentException exception = assertThrows(ShipmentException.class, shipmentWithProblematicParcel::validate);
        
        assertNotNull(exception.getUserMessage(), "ShipmentException user message should not be null.");
        assertTrue(exception.getUserMessage().contains("Shipment contains an invalid parcel"), "ShipmentException message is incorrect. Was: " + exception.getUserMessage());
        
        assertNotNull(exception.getCause(), "ShipmentException should have a cause.");
        assertTrue(exception.getCause() instanceof ParcelException, "Cause should be ParcelException.");
        ParcelException cause = (ParcelException) exception.getCause(); 
        assertNotNull(cause.getUserMessage(), "ParcelException (cause) user message should not be null.");
        assertTrue(cause.getUserMessage().contains("Item type cannot be null or empty"), "ParcelException (cause) message is incorrect. Was: " + cause.getUserMessage());
    }
}