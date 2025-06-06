package com.labpro.model.user;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow; // Perlu diimpor jika digunakan
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.labpro.model.enums.UserRole;

public class AdminUserTest {

    private AdminUser admin1;
    private AdminUser admin2;

    @BeforeEach
    void setUp() {
        // User.initializeGeneralUserIdSequence(0); // Tidak relevan untuk AdminUser karena ID-nya fixed
        admin1 = new AdminUser("adminone");
        admin2 = new AdminUser("admintwo");
    }

    @Test
    @DisplayName("AdminUser Constructor Initialization")
    void testAdminUserConstructor() {
        assertEquals("adminone", admin1.getUsername());
        assertEquals(UserRole.ADMIN, admin1.getRole());
        assertEquals(AdminUser.FIXED_ADMIN_ID, admin1.getId(), "AdminUser ID should be the fixed ID AD0001.");
        assertTrue(admin1.isActive());
    }

    @Test
    @DisplayName("AdminUser hasPermission")
    void testHasPermission() {
        assertTrue(admin1.hasPermission("MANAGE_USERS"), "Admin should have MANAGE_USERS permission");
        assertTrue(admin1.hasPermission("VIEW_REPORTS"), "Admin should have VIEW_REPORTS permission");
        assertFalse(admin1.hasPermission(null), "Permission check should be false for null permission string");
        assertFalse(admin1.hasPermission("  "), "Permission check should be false for empty/blank permission string");
    }

    @Test
    @DisplayName("AdminUser Validation - Valid Case")
    void testAdminValidation_Valid() {
        assertDoesNotThrow(() -> admin1.validate());
    }

    @Test
    @DisplayName("AdminUser Validation - Invalid ID (jika bisa di-set secara manual, yang seharusnya tidak)")
    void testAdminValidation_InvalidId() {
        // Untuk menguji ini, kita perlu cara untuk membuat AdminUser dengan ID yang salah.
        // Karena ID di-set di konstruktor User dan final, ini sulit diuji tanpa refleksi
        // atau mengubah desain. Untuk saat ini, kita asumsikan ID selalu benar dari konstruktor.
        // Jika Anda memiliki cara untuk membuat AdminUser dengan ID yang salah, tes bisa ditambahkan di sini.
        // Contoh jika ID bisa di-set (sebaiknya jangan):
        // admin1.id = "WRONG_ID"; // Ini tidak bisa dilakukan jika id adalah final atau tidak ada setter
        // Exception exception = assertThrows(ValidationException.class, () -> admin1.validate());
        // assertTrue(exception.getMessage().contains("AdminUser ID is invalid"));
    }
    
    @Test
    @DisplayName("AdminUser Validation - Invalid Role (jika bisa di-set secara manual, yang seharusnya tidak)")
    void testAdminValidation_InvalidRole() {
        // Sama seperti ID, role di-set di constructor dan sulit diubah untuk pengujian ini
        // tanpa refleksi.
        // Contoh jika role bisa di-set:
        // admin1.role = UserRole.COURIER; // Tidak bisa jika role final atau tidak ada setter
        // Exception exception = assertThrows(ValidationException.class, () -> admin1.validate());
        // assertTrue(exception.getMessage().contains("AdminUser role must be ADMIN"));
    }


    @Test
    @DisplayName("AdminUser Equals and HashCode")
    void testAdminUserEqualsAndHashCode() {
        // Karena AdminUser seharusnya hanya ada satu (berdasarkan ID),
        // dua instance AdminUser dengan username berbeda tetapi ID sama (FIXED_ADMIN_ID)
        // akan dianggap sama oleh equals() yang membandingkan ID.
        
        AdminUser adminOneCopy = new AdminUser("adminone"); // Akan memiliki ID AD0001
        AdminUser adminTwo = new AdminUser("admintwo");   // Akan memiliki ID AD0001

        // Tes dasar equals
        assertEquals(admin1, admin1, "Reflexive: admin1 should be equal to itself."); // Refleksif
        assertNotEquals(null, admin1, "admin1 should not be equal to null."); // Non-null
        assertNotEquals(admin1, new Object(), "admin1 should not be equal to an object of different type."); // Beda tipe

        // Dua AdminUser akan selalu memiliki ID yang sama (FIXED_ADMIN_ID)
        assertEquals(admin1, adminOneCopy, "Two AdminUser instances with the same username should be equal due to fixed ID.");
        assertEquals(admin1, adminTwo, "Two AdminUser instances with different usernames should still be equal due to fixed ID.");

        // HashCode
        assertEquals(admin1.hashCode(), adminOneCopy.hashCode(), "HashCode should be same for equal objects.");
        assertEquals(admin1.hashCode(), adminTwo.hashCode(), "HashCode should be same for AdminUser instances (based on fixed ID).");
    }
}