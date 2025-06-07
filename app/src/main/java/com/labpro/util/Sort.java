package com.labpro.util;

import java.util.ArrayList; // Pastikan enum Direction sudah ada
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import com.labpro.model.enums.Direction;

public class Sort {

    private List<Order> orders; // Daftar kriteria pengurutan

    /**
     * Konstruktor default.
     * Membuat objek Sort tanpa kriteria urutan awal.
     */
    public Sort() {
        this.orders = new ArrayList<>(); //
    }

    /**
     * Konstruktor privat untuk penggunaan internal oleh metode fluent.
     * @param orders List Order yang sudah ada.
     */
    private Sort(List<Order> orders) {
        this.orders = new ArrayList<>(orders);
    }

    /**
     * Membuat objek Sort berdasarkan satu atau lebih properti dengan arah default (ASC).
     * @param properties Nama properti yang akan diurutkan.
     * @return Objek Sort baru.
     */
    public static Sort by(String... properties) {
        if (properties == null || properties.length == 0) {
            throw new IllegalArgumentException("Properties array cannot be null or empty for Sort.by().");
        }
        List<Order> newOrders = Arrays.stream(properties)
                                      .map(prop -> new Order(prop, Direction.ASC)) // Default ke ASC
                                      .collect(Collectors.toList());
        return new Sort(newOrders);
    }

    /**
     * Membuat objek Sort berdasarkan Order yang sudah ada.
     * @param orders Daftar Order.
     * @return Objek Sort baru.
     */
    public static Sort by(List<Order> orders) {
        if (orders == null || orders.isEmpty()) {
            return new Sort(); // Kembalikan Sort kosong jika tidak ada order
        }
        return new Sort(new ArrayList<>(orders)); // Buat salinan list
    }
    
    /**
     * Menambahkan kriteria urutan baru ke objek Sort yang ada.
     * @param property Nama properti untuk kriteria baru.
     * @return Objek Sort baru dengan kriteria tambahan (immutable style).
     */
    public Sort and(String property) { // Mengganti `by(String property)` instance method
        if (property == null || property.trim().isEmpty()) {
            throw new IllegalArgumentException("Property name cannot be null or empty for Sort.and().");
        }
        List<Order> newOrders = new ArrayList<>(this.orders);
        newOrders.add(new Order(property, Direction.ASC)); // Default ASC untuk .and()
        return new Sort(newOrders);
    }
    
    /**
     * Menambahkan kriteria urutan baru (objek Order) ke objek Sort yang ada.
     * @param order Objek Order baru.
     * @return Objek Sort baru dengan kriteria tambahan.
     */
    public Sort and(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("Order cannot be null for Sort.and().");
        }
        List<Order> newOrders = new ArrayList<>(this.orders);
        newOrders.add(order);
        return new Sort(newOrders);
    }


    /**
     * Mengatur arah pengurutan menjadi ASCENDING untuk kriteria terakhir yang ditambahkan.
     * Jika tidak ada kriteria, metode ini tidak berpengaruh atau bisa melempar exception.
     * @return Objek Sort baru dengan arah yang diubah (immutable style).
     */
    public Sort ascending() { //
        if (this.orders.isEmpty()) {
            // Bisa throw exception atau return this (tidak ada efek)
            // throw new IllegalStateException("Cannot set direction without any order criteria.");
            return this; 
        }
        List<Order> newOrders = new ArrayList<>();
        for (int i = 0; i < this.orders.size() - 1; i++) {
            newOrders.add(this.orders.get(i));
        }
        Order lastOrder = this.orders.get(this.orders.size() - 1);
        newOrders.add(new Order(lastOrder.getProperty(), Direction.ASC));
        return new Sort(newOrders);
    }

    /**
     * Mengatur arah pengurutan menjadi DESCENDING untuk kriteria terakhir yang ditambahkan.
     * Jika tidak ada kriteria, metode ini tidak berpengaruh atau bisa melempar exception.
     * @return Objek Sort baru dengan arah yang diubah (immutable style).
     */
    public Sort descending() { //
        if (this.orders.isEmpty()) {
            // throw new IllegalStateException("Cannot set direction without any order criteria.");
            return this;
        }
        List<Order> newOrders = new ArrayList<>();
        for (int i = 0; i < this.orders.size() - 1; i++) {
            newOrders.add(this.orders.get(i));
        }
        Order lastOrder = this.orders.get(this.orders.size() - 1);
        newOrders.add(new Order(lastOrder.getProperty(), Direction.DESC));
        return new Sort(newOrders);
    }

    /**
     * Mendapatkan daftar semua kriteria pengurutan (Order).
     * @return List Order yang tidak bisa dimodifikasi.
     */
    public List<Order> getOrders() {
        return Collections.unmodifiableList(this.orders); //
    }

    /**
     * Mengecek apakah ada kriteria sorting yang ditentukan.
     * @return true jika ada kriteria sorting, false jika tidak.
     */
    public boolean isSorted() {
        return !this.orders.isEmpty();
    }

    @Override
    public String toString() {
        if (orders.isEmpty()) {
            return "Sort.unsorted()";
        }
        return "Sort.by(" +
               orders.stream()
                     .map(order -> order.getProperty() + ": " + order.getDirection())
                     .collect(Collectors.joining(", ")) +
               ")";
    }
}