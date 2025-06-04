// package com.labpro.model.user;

// import com.labpro.exception.ValidationException;
// import com.labpro.model.enums.UserRole;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import static org.junit.jupiter.api.Assertions.*;

// public class AdminUserTest {

//     private AdminUser admin1;
//     private AdminUser admin2;
//     // Versi AdminUser yang disarankan tanpa adminLevel eksplisit, karena hanya satu admin.
//     // Jika masih menggunakan adminLevel, sesuaikan tesnya.
//     // Untuk contoh ini, saya akan asumsikan versi sederhana tanpa adminLevel eksplisit
//     // (atau dengan adminLevel yang di-set internal ke suatu nilai default).

//     @BeforeEach
//     void setUp() {
//         // Jika User.initializeIdSequence ada dan diperlukan
//         // User.initializeIdSequence(0); 
//         admin1 = new AdminUser("adminone"); // Asumsi konstruktor hanya butuh username
//         admin2 = new AdminUser("admintwo");
//     }

//     @Test
//     @DisplayName("AdminUser Constructor Initialization")
//     void testAdminUserConstructor() {
//         assertEquals("adminone", admin1.getUsername());
//         assertEquals(UserRole.ADMIN, admin1.getRole());
//         assertTrue(admin1.getId().startsWith("US"));
//         assertTrue(admin1.isActive());
//         // Jika masih ada getAdminLevel(), tes itu juga:
//         // assertEquals("SUPER_ADMIN", admin1.getAdminLevel()); // Jika ada nilai default
//     }

//     @Test
//     @DisplayName("AdminUser hasPermission (Simple)")
//     void testHasPermission() {
//         assertTrue(admin1.hasPermission("MANAGE_USERS"), "Admin should have MANAGE_USERS permission");
//         assertTrue(admin1.hasPermission("VIEW_REPORTS"), "Admin should have VIEW_REPORTS permission");
//         assertFalse(admin1.hasPermission(null), "Permission check should be false for null permission string");
//         assertFalse(admin1.hasPermission("  "), "Permission check should be false for empty permission string");
//     }

//     @Test
//     @DisplayName("AdminUser Validation - Valid Case")
//     void testAdminValidation_Valid() {
//         assertDoesNotThrow(() -> admin1.validate());
//     }
    
//     // Jika AdminUser memiliki validasi spesifik, tambahkan tes untuk itu.
//     // Misalnya, jika adminLevel masih ada dan harus non-null:
//     /*
//     @Test
//     @DisplayName("AdminUser Construction - Null AdminLevel")
//     void testAdminUserConstruction_NullAdminLevel() {
//         // Jika adminLevel diset via constructor dan bisa null
//         Exception exception = assertThrows(IllegalArgumentException.class, () -> {
//             new AdminUser("testadmin", null); // Asumsi constructor AdminUser(username, adminLevel)
//         });
//         assertTrue(exception.getMessage().contains("Admin level cannot be null"));
//     }
//     */

//     @Test
//     @DisplayName("AdminUser Equals and HashCode")
//     void testAdminUserEqualsAndHashCode() {
//         AdminUser admin1Clone = new AdminUser("adminone"); // Akan punya ID berbeda
//         AdminUser admin1SameAttributesDifferentId = new AdminUser("adminone");

//         // Tes dasar equals
//         assertTrue(admin1.equals(admin1)); // Refleksif
//         assertFalse(admin1.equals(null)); // Non-null
//         assertFalse(admin1.equals(new Object())); // Beda tipe

//         // Karena ID digenerate dan unik, dua instance baru tidak akan pernah equals
//         // kecuali equals hanya membandingkan username (dan adminLevel jika ada) dan BUKAN ID.
//         // Berdasarkan implementasi User dan AdminUser sebelumnya, equals akan berdasarkan ID.
//         assertFalse(admin1.equals(admin1Clone), "Two new AdminUser instances should not be equal due to different IDs");
        
//         // Jika Anda bisa mengontrol ID (misal, ada setter untuk ID - tidak direkomendasikan untuk model),
//         // baru bisa dites kesamaan berdasarkan atribut lain.
//         // Untuk saat ini, karena ID unik, kita hanya bisa tes bahwa objek dengan ID berbeda tidak sama.
        
//         // HashCode
//         assertEquals(admin1.hashCode(), admin1.hashCode()); // Konsisten
//         // Seharusnya admin1.hashCode() != admin1Clone.hashCode() karena ID berbeda
//         assertNotEquals(admin1.hashCode(), admin1Clone.hashCode());
//     }
// }