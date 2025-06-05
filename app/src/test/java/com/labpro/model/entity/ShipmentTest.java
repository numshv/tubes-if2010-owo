// package com.labpro.model.entity;

// import com.labpro.exception.ShipmentException;
// import com.labpro.model.enums.ShipmentStatus;
// import com.labpro.model.enums.ShipmentType;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import static org.junit.jupiter.api.Assertions.*;
// import java.time.LocalDateTime;
// import java.util.ArrayList;

// // Subclass konkret untuk testing Shipment
// class ConcreteShipment extends Shipment {
//     public ConcreteShipment(String destination, String senderName, String senderPhone, String recipientName, String recipientPhone, ShipmentType type) throws ShipmentException {
//         super(destination, senderName, senderPhone, recipientName, recipientPhone);
//         this.setType(type); // Set type karena Shipment.java constructor tidak set
//         // Tidak panggil validate() di sini, biarkan tes yang memanggilnya jika perlu
//     }
//     // Jika validate di Shipment masih abstrak, implementasikan:
//     // @Override public void validate() throws ShipmentException { super.validate(); }
// }

// public class ShipmentTest {

//     private ConcreteShipment shipment1;
//     private final String validPhone = "081234567890";


//     @BeforeEach
//     void setUp() throws ShipmentException {
//         // Reset sequence jika ada dan diperlukan
//         // Shipment.initializeShipmentIdSequence(0);
//         // Shipment.initializeNoResiSequence(0);

//         shipment1 = new ConcreteShipment(
//             "Test Destination", "Sender Test", validPhone,
//             "Recipient Test", validPhone, ShipmentType.DOMESTIC
//         );
//     }

//     @Test
//     @DisplayName("Test Shipment ID and NoResi Generation")
//     void testShipmentIdAndNoResiGeneration() {
//         assertNotNull(shipment1.getId());
//         assertTrue(shipment1.getId().matches("^SH[0-9A-Z]{6}$"), "Shipment ID format SHXXXXXX");
//         assertTrue(shipment1.getNoResi() > 0, "NoResi should be positive");

//         ConcreteShipment shipment2 = null;
//         try {
//             shipment2 = new ConcreteShipment("Dest2", "Sender2", validPhone, "Recip2", validPhone, ShipmentType.INTERNATIONAL);
//         } catch (ShipmentException e) {
//             fail("Shipment creation failed: " + e.getMessage());
//         }
//         assertNotNull(shipment2.getId());
//         assertTrue(shipment2.getNoResi() > 0);
//         assertNotEquals(shipment1.getId(), shipment2.getId(), "Shipment IDs should be unique");
//         assertNotEquals(shipment1.getNoResi(), shipment2.getNoResi(), "NoResi should be unique");
//     }

//     @Test
//     @DisplayName("Test Shipment Constructor Initialization")
//     void testShipmentConstructor() {
//         assertEquals("Test Destination", shipment1.getDestination());
//         assertEquals("Sender Test", shipment1.getSenderName());
//         assertEquals(validPhone, shipment1.getSenderPhone());
//         assertEquals("Recipient Test", shipment1.getRecipientName());
//         assertEquals(validPhone, shipment1.getRecipientPhone());
//         assertEquals(ShipmentStatus.WAITING_CONFIRMATION, shipment1.getStatus());
//         assertEquals(ShipmentType.DOMESTIC, shipment1.getType());
//         assertNotNull(shipment1.getCreatedDate());
//         assertNotNull(shipment1.getUpdatedDate());
//         assertNotNull(shipment1.getParcels());
//         assertTrue(shipment1.getParcels().isEmpty());
//         assertNotNull(shipment1.getStatusLogs());
//         assertTrue(shipment1.getStatusLogs().isEmpty());
//     }

//     @Test
//     @DisplayName("Test Add and Remove Parcel")
//     void testAddRemoveParcel() throws Exception { // Tambahkan throws Exception untuk Parcel constructor
//         Parcel parcel1 = new Parcel(new Dimension3D(10,10,10), 1, "Electronics");
//         Parcel parcel2 = new Parcel(new Dimension3D(5,5,5), 0.5, "Books");

//         shipment1.addParcel(parcel1);
//         assertEquals(1, shipment1.getParcels().size());
//         assertTrue(shipment1.getParcels().contains(parcel1));
//         assertEquals(shipment1, parcel1.getAssociatedShipment());

//         shipment1.addParcel(parcel2);
//         assertEquals(2, shipment1.getParcels().size());

//         shipment1.removeParcel(parcel1);
//         assertEquals(1, shipment1.getParcels().size());
//         assertFalse(shipment1.getParcels().contains(parcel1));
//         assertNull(parcel1.getAssociatedShipment());

//         // Test remove non-existing parcel
//         assertThrows(IllegalArgumentException.class, () -> {
//             shipment1.removeParcel(parcel1); // parcel1 sudah diremove
//         });
        
//         // Test remove null parcel
//         assertThrows(IllegalArgumentException.class, () -> {
//             shipment1.removeParcel(null);
//         });
//     }
    
//     @Test
//     @DisplayName("Test Add Null Parcel")
//     void testAddNullParcel() {
//         assertThrows(IllegalArgumentException.class, () -> {
//             shipment1.addParcel(null);
//         });
//     }


//     @Test
//     @DisplayName("Test Update Status - Valid Transition")
//     void testUpdateStatus_Valid() throws Exception { // Courier bisa null di constructor
//         Courier courier = new Courier("Test Courier", com.labpro.model.enums.Gender.MALE, LocalDate.now().minusYears(20), "path/to/photo.jpg");
//         shipment1.assignCourier(courier);
        
//         // Dari WAITING_CONFIRMATION ke PROCESSING
//         LocalDateTime beforeUpdate = shipment1.getUpdatedDate();
//         assertDoesNotThrow(() -> shipment1.updateStatus(ShipmentStatus.PROCESSING, "Order confirmed"));
//         assertEquals(ShipmentStatus.PROCESSING, shipment1.getStatus());
//         assertEquals(1, shipment1.getStatusLogs().size());
//         StatusLog log = shipment1.getStatusLogs().get(0);
//         assertEquals(ShipmentStatus.PROCESSING, log.getStatus());
//         assertEquals("Order confirmed", log.getMessage());
//         assertEquals(courier.getName(), log.getUpdatedBy());
//         assertTrue(shipment1.getUpdatedDate().isAfter(beforeUpdate) || shipment1.getUpdatedDate().isEqual(beforeUpdate)); // Bisa sangat cepat
//     }
    
//     @Test
//     @DisplayName("Test Update Status - Valid Transition No Courier")
//     void testUpdateStatus_Valid_NoCourier() {
//         // shipment1.assignCourier(null); // Kurir tidak diassign
        
//         LocalDateTime beforeUpdate = shipment1.getUpdatedDate();
//         assertDoesNotThrow(() -> shipment1.updateStatus(ShipmentStatus.PROCESSING, "Order confirmed by system"));
//         assertEquals(ShipmentStatus.PROCESSING, shipment1.getStatus());
//         assertEquals(1, shipment1.getStatusLogs().size());
//         StatusLog log = shipment1.getStatusLogs().get(0);
//         assertEquals(ShipmentStatus.PROCESSING, log.getStatus());
//         assertEquals("Order confirmed by system", log.getMessage());
//         assertEquals("SYSTEM", log.getUpdatedBy()); // Cek default user jika kurir null
//         assertTrue(shipment1.getUpdatedDate().isAfter(beforeUpdate) || shipment1.getUpdatedDate().isEqual(beforeUpdate));
//     }


//     @Test
//     @DisplayName("Test Update Status - Invalid Transition")
//     void testUpdateStatus_Invalid() {
//         // WAITING_CONFIRMATION tidak bisa langsung ke ARRIVED
//         assertThrows(IllegalArgumentException.class, () -> {
//             shipment1.updateStatus(ShipmentStatus.ARRIVED, "Skipped steps");
//         });
//     }
    
//     @Test
//     @DisplayName("Test Update Status - Null New Status")
//     void testUpdateStatus_NullStatus() {
//         assertThrows(IllegalArgumentException.class, () -> {
//             shipment1.updateStatus(null, "Null status update");
//         });
//     }


//     @Test
//     @DisplayName("Test Assign Courier")
//     void testAssignCourier() throws Exception {
//         Courier courier = new Courier("Courier Budi", com.labpro.model.enums.Gender.MALE, LocalDate.now().minusYears(25), "photo.png");
//         shipment1.assignCourier(courier);
//         assertEquals(courier, shipment1.getAssignedCourier());

//         shipment1.assignCourier(null); // Test unassign
//         assertNull(shipment1.getAssignedCourier());
//     }

//     @Test
//     @DisplayName("Test Shipment Validation - Valid Case")
//     void testShipmentValidation_Valid() {
//          // Panggil validate() setelah semua setup, terutama type sudah di set oleh ConcreteShipment
//         assertDoesNotThrow(() -> shipment1.validate());
//     }

//     @Test
//     @DisplayName("Test Shipment Validation - Invalid Sender Phone")
//     void testShipmentValidation_InvalidSenderPhone() throws ShipmentException {
//         ConcreteShipment invalidShipment = new ConcreteShipment(
//             "Test Dest", "Valid Sender", "123", // Invalid phone
//             "Valid Recipient", validPhone, ShipmentType.DOMESTIC
//         );
//         Exception exception = assertThrows(ShipmentException.class, invalidShipment::validate);
//         assertEquals("Sender phone number must be 10-15 digits and contain only numbers.", exception.getMessage());
//     }

//     @Test
//     @DisplayName("Test Shipment Validation - Invalid Recipient Phone")
//     void testShipmentValidation_InvalidRecipientPhone() throws ShipmentException {
//         ConcreteShipment invalidShipment = new ConcreteShipment(
//             "Test Dest", "Valid Sender", validPhone,
//             "Valid Recipient", "abc", ShipmentType.DOMESTIC // Invalid phone
//         );
//         Exception exception = assertThrows(ShipmentException.class, invalidShipment::validate);
//         assertEquals("Recipient phone number must be 10-15 digits and contain only numbers.", exception.getMessage());
//     }
    
//     @Test
//     @DisplayName("Test Shipment Validation - Null Type (jika bisa terjadi sebelum validate)")
//     void testShipmentValidation_NullType() throws ShipmentException {
//         // Untuk menguji ini, kita perlu cara membuat Shipment dimana type nya null sebelum validate dipanggil.
//         // Konstruktor ConcreteShipment sudah menset type.
//         // Jika kita buat konstruktor ConcreteShipment yang tidak set type:
//         class UntypedShipment extends Shipment {
//             public UntypedShipment(String dest, String sName, String sPhone, String rName, String rPhone) throws ShipmentException {
//                 super(dest,sName,sPhone,rName,rPhone);
//                 // type tidak diset
//             }
//         }
//         UntypedShipment untyped = new UntypedShipment("Dest", "Sender", validPhone, "Recip", validPhone);
//         Exception exception = assertThrows(ShipmentException.class, untyped::validate);
//         assertEquals("Shipment type cannot be null.", exception.getMessage());
//     }
// }