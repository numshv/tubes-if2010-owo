package com.labpro.model.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class Dimension3DTest {

    @Test
    @DisplayName("Constructor and Getters - Valid Dimensions")
    void testConstructorAndGetters_ValidDimensions() {
        double length = 10.5;
        double width = 5.2;
        double height = 2.0;
        Dimension3D dim = new Dimension3D(length, width, height);

        assertEquals(length, dim.getLength(), "Length should match constructor input.");
        assertEquals(width, dim.getWidth(), "Width should match constructor input.");
        assertEquals(height, dim.getHeight(), "Height should match constructor input.");
    }

    @Test
    @DisplayName("Get Volume - Valid Dimensions")
    void testGetVolume_ValidDimensions() {
        Dimension3D dim = new Dimension3D(10, 5, 2);
        double expectedVolume = 10 * 5 * 2;
        assertEquals(expectedVolume, dim.getVolume(), "Volume should be length * width * height.");
    }

    @Test
    @DisplayName("Constructor - Zero Length")
    void testConstructor_ZeroLength() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            new Dimension3D(0, 5, 2)
        );
        assertEquals("length, width, and height must be greater than zero", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor - Negative Width")
    void testConstructor_NegativeWidth() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            new Dimension3D(10, -5, 2)
        );
        assertEquals("length, width, and height must be greater than zero", exception.getMessage());
    }

    @Test
    @DisplayName("Constructor - Zero Height")
    void testConstructor_ZeroHeight() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
            new Dimension3D(10, 5, 0)
        );
        assertEquals("length, width, and height must be greater than zero", exception.getMessage());
    }
    
    @Test
    @DisplayName("ToString Method")
    void testToString() {
        Dimension3D dim = new Dimension3D(3, 4, 5);
        String expected = "Dimension3D{length=3.0, width=4.0, height=5.0, volume=60.0}";
        assertEquals(expected, dim.toString());
    }
}