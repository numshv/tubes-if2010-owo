// package com.labpro.model.user;

// import com.labpro.exception.ValidationException;
// import com.labpro.model.enums.UserRole;
// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.DisplayName;
// import org.junit.jupiter.api.Test;
// import static org.junit.jupiter.api.Assertions.*;

// // Karena User abstrak, kita buat mock/stub atau uji melalui turunan.
// // Di sini, kita akan fokus pada apa yang bisa diuji dari User.java, seperti ID generation (jika dibuat publik untuk tes)
// // dan validasi dasar jika validate() tidak abstrak lagi.

// // Kita akan membuat subclass dummy untuk keperluan tes konstruktor dan metode abstrak.
// class ConcreteUser extends User {
//     public ConcreteUser(String username, UserRole role) {
//         super(username, role);
//     }

//     @Override
//     public boolean equals(Object obj) {
//         if (this == obj) return true;
//         if (obj == null || getClass() != obj.getClass()) return false;
//         User other = (User) obj;
//         return getId().equals(other.getId());
//     }
//     // validate() di User.java sudah tidak abstrak, jadi tidak perlu override jika tidak ada tambahan.
//     // Jika masih abstrak di versi Anda, Anda perlu implementasi minimal:
//     // @Override
//     // public void validate() throws LogisticsException { super.validate(); }
// }

// public class UserTest {

//     private ConcreteUser user1;
//     private ConcreteUser user2;

//     @BeforeEach
//     void setUp() {
//         // Reset sequence untuk konsistensi tes (jika memungkinkan dan diperlukan)
//         // User.initializeIdSequence(0); // Jika ada metode ini di User.java
//         user1 = new ConcreteUser("testuser1", UserRole.ADMIN);
//         user2 = new ConcreteUser("testuser2", UserRole.COURIER);
//     }

//     @Test
//     @DisplayName("Test User ID Generation Format and Uniqueness")
//     void testUserIdGeneration() {
//         assertNotNull(user1.getId());
//         assertTrue(user1.getId().matches("^US[0-9A-Z]{4}$"), "User ID format should be USXXXX");

//         assertNotNull(user2.getId());
//         assertTrue(user2.getId().matches("^US[0-9A-Z]{4}$"), "User ID format should be USXXXX");

//         assertNotEquals(user1.getId(), user2.getId(), "User IDs should be unique");
//     }

//     @Test
//     @DisplayName("Test User Constructor Initialization")
//     void testUserConstructor() {
//         assertEquals("testuser1", user1.getUsername());
//         assertEquals(UserRole.ADMIN, user1.getRole());
//         assertTrue(user1.isActive(), "User should be active by default");
//     }

//     @Test
//     @DisplayName("Test setActive Method")
//     void testSetActive() {
//         user1.setActive(false);
//         assertFalse(user1.isActive());
//         user1.setActive(true);
//         assertTrue(user1.isActive());
//     }

//     @Test
//     @DisplayName("Test User Authentication (Basic)")
//     void testAuthenticate() {
//         assertTrue(user1.authenticate("testuser1"), "Authentication should succeed with correct username");
//         assertFalse(user1.authenticate("wronguser"), "Authentication should fail with incorrect username");
//     }

//     @Test
//     @DisplayName("Test User Validation - Valid Case")
//     void testUserValidation_Valid() {
//         assertDoesNotThrow(() -> user1.validate(), "Validation should pass for a valid user");
//     }

//     @Test
//     @DisplayName("Test User Validation - Null Username in Constructor")
//     void testUserConstruction_NullUsername() {
//         Exception exception = assertThrows(IllegalArgumentException.class, () -> {
//             new ConcreteUser(null, UserRole.ADMIN);
//         });
//         assertEquals("Username cannot be null or empty during User construction.", exception.getMessage());
//     }
    
//     @Test
//     @DisplayName("Test User Validation - Empty Username in Constructor")
//     void testUserConstruction_EmptyUsername() {
//         Exception exception = assertThrows(IllegalArgumentException.class, () -> {
//             new ConcreteUser("   ", UserRole.ADMIN);
//         });
//         assertEquals("Username cannot be null or empty during User construction.", exception.getMessage());
//     }

//     @Test
//     @DisplayName("Test User Validation - Null Role in Constructor")
//     void testUserConstruction_NullRole() {
//          Exception exception = assertThrows(IllegalArgumentException.class, () -> {
//             new ConcreteUser("testuser", null);
//         });
//         assertEquals("UserRole cannot be null during User construction.", exception.getMessage());
//     }


//     @Test
//     @DisplayName("Test User Validation - Invalid Username (too short)")
//     void testUserValidation_ShortUsername() {
//         // Username diset via constructor, jika ingin tes username invalid pasca-konstruksi,
//         // perlu setter atau subclass yang mengizinkannya untuk diubah ke nilai invalid.
//         // Karena validasi ada di User.validate(), dan username di set di constructor User,
//         // kita perlu cara untuk membuat User dengan username yang akan gagal validasi.
//         // Constructor User sudah memiliki pengecekan null/empty.
//         // Pengecekan panjang username ada di User.validate().
//         ConcreteUser shortUsernameUser = new ConcreteUser("us", UserRole.ADMIN); // Asumsi constructor tidak validasi panjang
        
//         Exception exception = assertThrows(ValidationException.class, () -> {
//             shortUsernameUser.validate();
//         });
//         assertEquals("Username must be at least 3 characters long.", exception.getMessage());
//     }
    
//     @Test
//     @DisplayName("Test User HashCode Consistency")
//     void testUserHashCode() {
//         assertEquals(user1.hashCode(), user1.hashCode(), "HashCode should be consistent");
//         // Jika ada user3 = new ConcreteUser("testuser1", UserRole.ADMIN) dengan ID SAMA (jika bisa diset manual)
//         // maka hashCode nya harus sama. Namun karena ID digenerate, ini sulit dites tanpa setter ID.
//         // Cukup tes konsistensi untuk objek yang sama.
//     }

//     // equals() di User abstrak, jadi diuji melalui subclassnya.
// }