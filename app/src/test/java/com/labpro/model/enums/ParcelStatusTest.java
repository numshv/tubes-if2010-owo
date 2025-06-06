// package com.labpro.model.enums;

// import static org.junit.jupiter.api.Assertions.assertEquals;
// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;

// class ParcelStatusTest {

//     @Test
//     @DisplayName("Test ParcelStatus Enum Values")
//     void testEnumValues() {
//         // Memastikan semua nilai enum yang diharapkan ada dan hanya itu
//         assertNotNull(ParcelStatus.valueOf("UNREGISTERED"));
//         assertNotNull(ParcelStatus.valueOf("REGISTERED"));

//         // Memastikan jumlah total enum sesuai
//         assertEquals(2, ParcelStatus.values().length);
//     }

//     @Test
//     @DisplayName("Test ParcelStatus toString (Optional but good practice)")
//     void testEnumToString() {
//         assertEquals("UNREGISTERED", ParcelStatus.UNREGISTERED.toString());
//         assertEquals("REGISTERED", ParcelStatus.REGISTERED.toString());
//     }
// }