package com.labpro.util;

import com.labpro.model.enums.Direction; // Pastikan enum Direction sudah ada

public class Order {

    private String property; // Nama properti/field yang akan diurutkan
    private Direction direction; // Arah pengurutan (ASC atau DESC)

    /**
     * Konstruktor default.
     * Biasanya tidak digunakan secara langsung jika Order dibuat melalui Sort.by().
     */
    public Order() {
        this.direction = Direction.ASC; // Default ke ascending
    }

    /**
     * Konstruktor untuk Order.
     * @param property Nama properti yang akan diurutkan.
     * @param direction Arah pengurutan (ASC atau DESC).
     */
    public Order(String property, Direction direction) {
        if (property == null || property.trim().isEmpty()) {
            throw new IllegalArgumentException("Property name cannot be null or empty for Order.");
        }
        this.property = property.trim();
        this.direction = (direction == null) ? Direction.ASC : direction; // Default ke ASC jika null
    }

    /**
     * Mendapatkan nama properti yang diurutkan.
     * @return Nama properti.
     */
    public String getProperty() {
        return this.property; //
    }

    /**
     * Mendapatkan arah pengurutan.
     * @return Arah (Direction.ASC atau Direction.DESC).
     */
    public Direction getDirection() {
        return this.direction; //
    }

    // Setter jika diperlukan, tapi biasanya Order bersifat immutable setelah dibuat.
    // public void setProperty(String property) { this.property = property; }
    // public void setDirection(Direction direction) { this.direction = direction; }

    @Override
    public String toString() {
        return "Order{" +
               "property='" + property + '\'' +
               ", direction=" + direction +
               '}';
    }
}