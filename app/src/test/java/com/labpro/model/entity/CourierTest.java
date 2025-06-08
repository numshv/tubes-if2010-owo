package com.labpro.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.labpro.exception.CourierException;
import com.labpro.model.enums.Gender;

class CourierTest {

    private Courier courier;
    private final String validName = "John Doe";
    private final Gender validGender = Gender.MALE;
    private final LocalDate validBirthDate = LocalDate.of(1990, 1, 1);
    private final String validPhotoPath = "/images/johndoe.png";
    private final String validno = "08123456789";

    @BeforeEach
    void setUp() throws CourierException {
        // Initialize courierIdSequence to ensure consistent ID generation for tests
        Courier.initializeCourierEntityIdSequence(0);
        courier = new Courier(validName, validGender, validBirthDate, validPhotoPath, validno);
    }

    @Test
    @DisplayName("Courier Constructor - Valid Data")
    void testCourierConstructor_ValidData() {
        assertNotNull(courier.getId(), "Courier ID should not be null.");
        assertTrue(courier.getId().matches("^CR[0-9A-Z]{4}$"), "Courier ID format should be CRXXXX. Got: " + courier.getId());
        assertEquals(validName, courier.getName(), "Name should match constructor input.");
        assertEquals(validGender, courier.getGender(), "Gender should match constructor input.");
        assertEquals(validBirthDate, courier.getBirthDate(), "Birth date should match constructor input.");
        assertEquals(validPhotoPath, courier.getPhotoPath(), "Photo path should match constructor input.");
        assertTrue(courier.isActive(), "Courier should be active by default.");
        assertNull(courier.getDeletedAt(), "DeletedAt should be null by default.");
    }

    @Test
    @DisplayName("Courier Constructor - Null Photo Path")
    void testCourierConstructor_NullPhotoPath() throws CourierException {
        Courier courierWithNullPhoto = new Courier(validName, validGender, validBirthDate, null, validno);
        assertNull(courierWithNullPhoto.getPhotoPath(), "Photo path should be null if null is passed to constructor.");
    }
    
    @Test
    @DisplayName("Courier Constructor - Empty Photo Path")
    void testCourierConstructor_EmptyPhotoPath() throws CourierException {
        Courier courierWithEmptyPhoto = new Courier(validName, validGender, validBirthDate, "   ", validno);
        assertNull(courierWithEmptyPhoto.getPhotoPath(), "Photo path should be null if empty string is passed to constructor.");
    }


    @Test
    @DisplayName("Courier ID Generation Uniqueness")
    void testCourierIdGeneration_Uniqueness() throws CourierException {
        Courier courier2 = new Courier("Jane Doe", Gender.FEMALE, LocalDate.of(1992, 2, 2), "/images/janedoe.png", "08123456789");
        assertNotEquals(courier.getId(), courier2.getId(), "Courier IDs should be unique.");
        assertTrue(courier2.getId().matches("^CR[0-9A-Z]{4}$"), "Courier 2 ID format should be CRXXXX. Got: " + courier2.getId());
    }

    @Test
    @DisplayName("Setters - Valid Values")
    void testSetters_ValidValues() {
        courier.setName("Jane Roe");
        assertEquals("Jane Roe", courier.getName());

        courier.setGender(Gender.FEMALE);
        assertEquals(Gender.FEMALE, courier.getGender());

        LocalDate newBirthDate = LocalDate.of(1995, 5, 5);
        courier.setBirthDate(newBirthDate);
        assertEquals(newBirthDate, courier.getBirthDate());

        courier.setPhotoPath("/images/janeroe.jpg");
        assertEquals("/images/janeroe.jpg", courier.getPhotoPath());

        courier.setActive(false);
        assertFalse(courier.isActive());
    }
    
    @Test
    @DisplayName("Set Photo Path - Null and Empty")
    void testSetPhotoPath_NullAndEmpty() {
        courier.setPhotoPath(null);
        assertNull(courier.getPhotoPath(), "Photo path should be updatable to null.");

        courier.setPhotoPath("   ");
        assertNull(courier.getPhotoPath(), "Photo path should be updatable to null if set with empty string.");
    }

    @Test
    @DisplayName("Soft Delete")
    void testSoftDelete() {
        courier.softDelete();
        assertFalse(courier.isActive(), "Courier should be inactive after soft delete.");
        assertNotNull(courier.getDeletedAt(), "DeletedAt should be set after soft delete.");
        assertTrue(courier.getDeletedAt().isBefore(LocalDateTime.now().plusSeconds(1)) && courier.getDeletedAt().isAfter(LocalDateTime.now().minusSeconds(1)), "DeletedAt should be current time.");
    }

    @Test
    @DisplayName("Validation - Null Name")
    void testValidation_NullName() {
        CourierException exception = assertThrows(CourierException.class, () ->
            new Courier(null, validGender, validBirthDate, validPhotoPath, validno)
        );
        assertEquals("Courier name cannot be null or empty", exception.getUserMessage());
    }
    
    @Test
    @DisplayName("Validation - Empty Name")
    void testValidation_EmptyName() {
         CourierException exception = assertThrows(CourierException.class, () ->
            new Courier("  ", validGender, validBirthDate, validPhotoPath, validno)
        );
        assertEquals("Courier name cannot be null or empty", exception.getUserMessage());
    }

    @Test
    @DisplayName("Validation - Short Name")
    void testValidation_ShortName() {
        CourierException exception = assertThrows(CourierException.class, () ->
            new Courier("Jo", validGender, validBirthDate, validPhotoPath, validno)
        );
        assertEquals("Courier name must be at least 3 characters long", exception.getUserMessage());
    }

    @Test
    @DisplayName("Validation - Null Gender")
    void testValidation_NullGender() {
         CourierException exception = assertThrows(CourierException.class, () ->
            new Courier(validName, null, validBirthDate, validPhotoPath, validno)
        );
        assertEquals("Courier gender cannot be null", exception.getUserMessage());
    }
    
    @Test
    @DisplayName("Set Gender - Null")
    void testSetGender_Null() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            courier.setGender(null)
        );
        assertEquals("Courier gender cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Validation - Null Birth Date")
    void testValidation_NullBirthDate() {
        CourierException exception = assertThrows(CourierException.class, () ->
            new Courier(validName, validGender, null, validPhotoPath, validno)
        );
        assertEquals("Courier birth date cannot be null", exception.getUserMessage());
    }
    
    @Test
    @DisplayName("Set Birth Date - Null")
    void testSetBirthDate_Null() {
         IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            courier.setBirthDate(null)
        );
        assertEquals("Courier birth date cannot be null.", exception.getMessage());
    }


    @Test
    @DisplayName("Validation - Future Birth Date")
    void testValidation_FutureBirthDate() {
        LocalDate futureDate = LocalDate.now().plusDays(1);
        CourierException exception = assertThrows(CourierException.class, () ->
            new Courier(validName, validGender, futureDate, validPhotoPath, validno)
        );
        assertEquals("Courier birth date cannot be in the future", exception.getUserMessage());
    }
    
    @Test
    @DisplayName("Set Birth Date - Future Date")
    void testSetBirthDate_FutureDate() {
        LocalDate futureDate = LocalDate.now().plusDays(1);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            courier.setBirthDate(futureDate)
        );
        assertEquals("Courier birth date cannot be in the future.", exception.getMessage());
    }

    @Test
    @DisplayName("Equals and HashCode - Same Object")
    void testEqualsAndHashCode_SameObject() {
        assertEquals(courier, courier, "Courier should be equal to itself.");
        assertEquals(courier.hashCode(), courier.hashCode(), "HashCode should be same for the same object.");
    }

    @Test
    @DisplayName("Equals and HashCode - Equal Objects")
    void testEqualsAndHashCode_EqualObjects() throws CourierException {
        // Create another Courier with the same ID. Since ID is auto-generated and unique per instance,
        // this test can only be truly done if we can set ID or if we consider equality based on other fields.
        // Courier.java's equals method only compares IDs.
        // For this test, we'll create a new instance which will have a different ID.
        Courier.initializeCourierEntityIdSequence(0); // Reset for courier1
        Courier courier1 = new Courier(validName, validGender, validBirthDate, validPhotoPath, validno);
        Courier.initializeCourierEntityIdSequence(0); // Reset for courier1Copy
        Courier courier1Copy = new Courier(validName, validGender, validBirthDate, validPhotoPath, validno);
        
        // courier1 and courier1Copy will have the same ID "CR0001" due to re-initialization of sequence
        assertEquals(courier1, courier1Copy, "Couriers with the same ID should be equal.");
        assertEquals(courier1.hashCode(), courier1Copy.hashCode(), "HashCodes should be same for equal objects.");
    }

    @Test
    @DisplayName("Equals - Different Objects")
    void testEquals_DifferentObjects() throws CourierException {
        Courier courier2 = new Courier("Jane Doe", Gender.FEMALE, LocalDate.of(1992, 2, 2), "/images/janedoe.png", "08123456789");
        assertNotEquals(courier, courier2, "Couriers with different IDs should not be equal.");
    }

    @Test
    @DisplayName("Equals - Null Object")
    void testEquals_NullObject() {
        assertNotEquals(null, courier, "Courier should not be equal to null.");
    }

    @Test
    @DisplayName("Equals - Different Class")
    void testEquals_DifferentClass() {
        assertNotEquals(courier, new Object(), "Courier should not be equal to an object of a different class.");
    }
}