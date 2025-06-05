// package com.labpro.model.enums;

// import org.junit.jupiter.api.Test;
// import static org.junit.jupiter.api.Assertions.*;

// class ParcelStatusTest {

//     @Test
//     void testFromShipmentStatus_validMappings() {
//         assertEquals(ParcelStatus.WAITING_CONFIRMATION, ParcelStatus.fromShipmentStatus(ShipmentStatus.WAITING_CONFIRMATION));
//         assertEquals(ParcelStatus.PROCESSING, ParcelStatus.fromShipmentStatus(ShipmentStatus.PROCESSING));
//         assertEquals(ParcelStatus.WAITING_COURIER, ParcelStatus.fromShipmentStatus(ShipmentStatus.WAITING_COURIER));
//         assertEquals(ParcelStatus.SHIPPED, ParcelStatus.fromShipmentStatus(ShipmentStatus.SHIPPED));
//         assertEquals(ParcelStatus.ARRIVED, ParcelStatus.fromShipmentStatus(ShipmentStatus.ARRIVED));
//         assertEquals(ParcelStatus.FAILED, ParcelStatus.fromShipmentStatus(ShipmentStatus.FAILED));
//     }

//     @Test
//     void testFromShipmentStatus_nullInput() {
//         Exception exception = assertThrows(IllegalArgumentException.class, () -> {
//             ParcelStatus.fromShipmentStatus(null);
//         });
//         assertEquals("shipmentStatus must not be null", exception.getMessage());
//     }

//     @Test
//     void testEnumValues() {
//         // Memastikan semua nilai enum yang diharapkan ada
//         assertNotNull(ParcelStatus.valueOf("REGISTERED"));
//         assertNotNull(ParcelStatus.valueOf("WAITING_CONFIRMATION"));
//         assertNotNull(ParcelStatus.valueOf("PROCESSING"));
//         assertNotNull(ParcelStatus.valueOf("WAITING_COURIER"));
//         assertNotNull(ParcelStatus.valueOf("SHIPPED"));
//         assertNotNull(ParcelStatus.valueOf("ARRIVED"));
//         assertNotNull(ParcelStatus.valueOf("FAILED"));

//         // Memastikan jumlah total enum sesuai
//         assertEquals(7, ParcelStatus.values().length);
//     }
// }