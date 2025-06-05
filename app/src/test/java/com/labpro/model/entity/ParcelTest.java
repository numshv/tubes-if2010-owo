// package com.labpro.model.entity;

// import com.labpro.exception.ParcelException;
// import com.labpro.model.enums.ParcelStatus;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import static org.junit.jupiter.api.Assertions.*;

// public class ParcelTest {

//     private Parcel parcel;
//     private Dimension3D validDimensions;

//     @BeforeEach
//     void setUp() throws ParcelException {
//         validDimensions = new Dimension3D(10, 20, 5);
//         // ID akan digenerate otomatis oleh constructor Parcel
//         parcel = new Parcel(validDimensions, 2.5, "Electronics");
//     }

//     @Test
//     @DisplayName("Parcel Constructor Initialization")
//     void testParcelConstructor() {
//         assertNotNull(parcel.getId(), "Parcel ID should be generated and not null");
//         assertEquals(validDimensions, parcel.getDimensions());
//         assertEquals(2.5, parcel.getWeight());
//         assertEquals("Electronics", parcel.getItemType());
//         assertEquals(ParcelStatus.REGISTERED, parcel.getStatus(), "Default status should be REGISTERED");
//         assertFalse(parcel.isAssigned(), "New parcel should not be assigned to a shipment");
//     }

//     @Test
//     @DisplayName("Parcel Constructor - Invalid Dimensions (via Dimension3D constructor)")
//     void testParcelConstructor_InvalidDimension3D() {
//         assertThrows(IllegalArgumentException.class, () -> {
//             new Dimension3D(0, 10, 10); // Length 0
//         }, "Dimension3D constructor should throw for non-positive dimensions");
//     }

//     @Test
//     @DisplayName("Parcel Constructor - Invalid Weight")
//     void testParcelConstructor_InvalidWeight() {
//         assertThrows(ParcelException.class, () -> {
//             new Parcel(validDimensions, 0, "Gadget");
//         }, "Parcel weight must be greater than zero");
//         assertThrows(ParcelException.class, () -> {
//             new Parcel(validDimensions, -1.0, "Gadget");
//         }, "Parcel weight must be greater than zero");
//     }
    
//     @Test
//     @DisplayName("Parcel Constructor - Null Item Type")
//     void testParcelConstructor_NullItemType() {
//         assertThrows(ParcelException.class, () -> {
//             new Parcel(validDimensions, 1.0, null);
//         });
//     }

//     @Test
//     @DisplayName("Parcel Constructor - Empty Item Type")
//     void testParcelConstructor_EmptyItemType() {
//         assertThrows(ParcelException.class, () -> {
//             new Parcel(validDimensions, 1.0, "   ");
//         });
//     }


//     @Test
//     @DisplayName("Test Update Parcel Status")
//     void testUpdateStatus() {
//         parcel.updateStatus(ParcelStatus.PROCESSING);
//         assertEquals(ParcelStatus.PROCESSING, parcel.getStatus());
//     }
    
//     @Test
//     @DisplayName("Test Update Parcel Status - Null Status")
//     void testUpdateStatus_Null() {
//          assertThrows(IllegalArgumentException.class, () -> {
//             parcel.updateStatus(null);
//         });
//     }


//     @Test
//     @DisplayName("Test Set Associated Shipment")
//     void testSetAssociatedShipment() throws Exception { // Shipment constructor throws ShipmentException
//         // Buat mock/dummy Shipment sederhana
//         Shipment dummyShipment = new ConcreteShipment("Dest", "Sender", "08111", "Recip", "08222", ShipmentType.DOMESTIC);
        
//         parcel.setAssociatedShipment(dummyShipment);
//         assertTrue(parcel.isAssigned());
//         assertEquals(dummyShipment, parcel.getAssociatedShipment());
//     }
    
//     @Test
//     @DisplayName("Test Set Associated Shipment - Null Shipment")
//     void testSetAssociatedShipment_Null() {
//          assertThrows(IllegalArgumentException.class, () -> {
//             parcel.setAssociatedShipment(null); // Sesuai implementasi Parcel.java, ini akan error
//         });
//     }


//     @Test
//     @DisplayName("Parcel Validation - Valid Case")
//     void testParcelValidation_Valid() {
//         assertDoesNotThrow(() -> parcel.validate());
//     }

//     // Tes validasi untuk kasus invalid sudah sebagian besar dicakup oleh tes konstruktor,
//     // karena konstruktor Parcel memanggil this.validate().
// }