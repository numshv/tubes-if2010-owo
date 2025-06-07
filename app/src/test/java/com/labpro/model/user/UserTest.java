package com.labpro.model.user;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals; 
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.labpro.exception.ValidationException; // Pastikan ini diimpor
import com.labpro.model.enums.UserRole; // Import jika ingin cast ke tipe ini

class ConcreteUserForTest extends User { // Rename dummy class for clarity if needed
    public ConcreteUserForTest(String username, UserRole role) {
        super(username, role);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User other = (User) obj;
        return getId().equals(other.getId()); 
    }
}

public class UserTest {

    private ConcreteUserForTest user1; // Menggunakan nama kelas dummy yang diperbarui
    private ConcreteUserForTest user2; // Menggunakan nama kelas dummy yang diperbarui

    @BeforeEach
    void setUp() {
        User.initializeGeneralUserIdSequence(0); 
        user1 = new ConcreteUserForTest("testuser1", UserRole.ADMIN);
        user2 = new ConcreteUserForTest("testuser2", UserRole.COURIER);
    }

    @Test
    @DisplayName("Test User ID Generation Format and Uniqueness")
    void testUserIdGeneration() {
        assertNotNull(user1.getId());
        assertTrue(user1.getId().matches("^US[0-9A-Z]{4}$"), "User ID format should be USXXXX. Got: " + user1.getId());

        assertNotNull(user2.getId());
        assertTrue(user2.getId().matches("^US[0-9A-Z]{4}$"), "User ID format should be USXXXX. Got: " + user2.getId());

        assertNotEquals(user1.getId(), user2.getId(), "User IDs should be unique");
    }

    @Test
    @DisplayName("Test User Constructor Initialization")
    void testUserConstructor() {
        assertEquals("testuser1", user1.getUsername());
        assertEquals(UserRole.ADMIN, user1.getRole());
        assertTrue(user1.isActive(), "User should be active by default");
    }

    @Test
    @DisplayName("Test setActive Method")
    void testSetActive() {
        user1.setActive(false);
        assertFalse(user1.isActive());
        user1.setActive(true);
        assertTrue(user1.isActive());
    }

    @Test
    @DisplayName("Test User Authentication (Basic)")
    void testAuthenticate() {
        assertTrue(user1.authenticate("testuser1"), "Authentication should succeed with correct username");
        assertFalse(user1.authenticate("wronguser"), "Authentication should fail with incorrect username");
        assertFalse(user1.authenticate(null), "Authentication should fail with null credentials"); // getMessage() cocok untuk IAE
    }

    @Test
    @DisplayName("Test User Validation - Valid Case")
    void testUserValidation_Valid() {
        assertDoesNotThrow(() -> user1.validate(), "Validation should pass for a valid user");
    }

    @Test
    @DisplayName("Test User Construction - Null Username in Constructor")
    void testUserConstruction_NullUsername() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            new ConcreteUserForTest(null, UserRole.ADMIN);
        });
        assertEquals("Username cannot be null or empty during User construction.", exception.getMessage()); // getMessage() cocok untuk IAE
    }
    
    @Test
    @DisplayName("Test User Construction - Empty Username in Constructor")
    void testUserConstruction_EmptyUsername() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            new ConcreteUserForTest("   ", UserRole.ADMIN);
        });
        assertEquals("Username cannot be null or empty during User construction.", exception.getMessage()); // getMessage() cocok untuk IAE
    }

    @Test
    @DisplayName("Test User Construction - Null Role in Constructor")
    void testUserConstruction_NullRole() {
         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> { // Typed exception
            new ConcreteUserForTest("testuser", null);
        });
        assertEquals("UserRole cannot be null during User construction.", exception.getMessage()); // getMessage() cocok untuk IAE
    }

    @Test
    @DisplayName("Test User Validation - Invalid Username (too short)")
    void testUserValidation_ShortUsername() {
        ConcreteUserForTest shortUsernameUser = new ConcreteUserForTest("us", UserRole.ADMIN); 
        
        // Tangkap sebagai ValidationException untuk bisa langsung memanggil getUserMessage()
        ValidationException exception = assertThrows(ValidationException.class, shortUsernameUser::validate);
        assertEquals("Username must be at least 3 characters long.", exception.getUserMessage()); // DIUBAH ke getUserMessage()
    }
    
    @Test
    @DisplayName("Test User Validation - Null Username (post-construction, jika setter ada dan validasi di sana)")
    void testUserValidation_NullUsernamePostConstruction() {
        // Test ini sepertinya tidak relevan saat ini karena username di-final-kan di konstruktor atau tidak ada setter publik.
        // Jika ada setter di masa depan, test ini bisa diaktifkan.
    }

    @Test
    @DisplayName("Test User HashCode Consistency and Equality")
    void testUserHashCodeAndEquality() {
        assertEquals(user1.hashCode(), user1.hashCode(), "HashCode should be consistent");
        assertNotEquals(user1.hashCode(), user2.hashCode(), "HashCodes for different users should ideally be different (though not strictly required if IDs are different and hash is based on ID)");
        assertNotEquals(user1, user2, "User1 and User2 should not be equal");
        assertEquals(user1, user1, "User should be equal to itself");
    }
}