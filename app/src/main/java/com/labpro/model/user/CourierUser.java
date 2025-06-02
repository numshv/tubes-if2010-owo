package com.labpro.model.user;

import java.util.Objects;

import com.labpro.exception.LogisticsException; // Tetap ada jika metode getAssignedShipments() akan diimplementasikan nanti
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.UserRole; // Ditambahkan untuk equals

public class CourierUser extends User {

    private Courier courierProfile; // Referensi ke objek Courier

    /**
     * Konstruktor untuk CourierUser.
     * @param username Username untuk user kurir, tidak boleh null atau kosong.
     * @param courierProfile Profil kurir yang terkait dengan user ini. Tidak boleh null.
     */
    public CourierUser(String username, Courier courierProfile) {
        super(username, UserRole.COURIER); // Panggil constructor superclass dengan role COURIER
        if (courierProfile == null) {
            throw new IllegalArgumentException("Courier profile cannot be null during CourierUser construction.");
        }
        this.courierProfile = courierProfile;
    }

    public Courier getCourierProfile() {
        return this.courierProfile;
    }

    public void setCourierProfile(Courier courierProfile) {
        if (courierProfile == null) {
            throw new IllegalArgumentException("Courier profile cannot be set to null.");
        }
        this.courierProfile = courierProfile;
    }

    /**
     * Mengambil daftar pengiriman yang ditugaskan ke kurir ini.
     * Implementasi detail akan bergantung pada bagaimana Anda mengambil data pengiriman.
     * Untuk saat ini, mengembalikan null atau list kosong.
     * @return Daftar Shipment, atau null/kosong jika belum ada implementasi.
     */
    public Shipment getAssignedShipments() {
        // TODO: Implementasi metode ini untuk mengambil data pengiriman dari repository
        // Misalnya, menggunakan shipmentRepository.findByCourier(this.courierProfile);
        System.out.println("TODO: Implement getAssignedShipments for CourierUser " + getUsername());
        return null;
    }

    @Override
    public void validate() throws LogisticsException {
        super.validate(); // Panggil validasi dari kelas User
        if (this.courierProfile == null) {
            throw new ValidationException("Courier profile cannot be null for a CourierUser.");
        }
        // Validasi courierProfile itu sendiri (memastikan objek Courier valid)
        // Ini bisa dilakukan di sini atau diserahkan pada validasi objek Courier secara terpisah.
        // Contoh:
        // try {
        //     this.courierProfile.validate();
        // } catch (CourierException e) {
        //     throw new ValidationException("Associated courier profile is invalid: " + e.getMessage(), e);
        // }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CourierUser that = (CourierUser) obj;
        return Objects.equals(getId(), that.getId()) && // Cek ID dari superclass
               Objects.equals(courierProfile, that.courierProfile); // Cek atribut spesifik CourierUser
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), courierProfile);
    }
}