package com.labpro.model.user;

import java.util.Objects;

import com.labpro.exception.LogisticsException;
import com.labpro.model.enums.UserRole;

public class AdminUser extends User {

    // adminLevel dihapus

    /**
     * Konstruktor untuk AdminUser.
     * Hanya akan ada satu admin dalam sistem.
     * @param username Username untuk admin, tidak boleh null atau kosong.
     */
    public AdminUser(String username) {
        super(username, UserRole.ADMIN); // Panggil constructor superclass dengan role ADMIN
    }

    // getAdminLevel() dan setAdminLevel() dihapus

    /**
     * Mengecek apakah admin memiliki izin tertentu.
     * Karena hanya ada satu admin dengan hak penuh, metode ini akan selalu true
     * untuk permission string yang valid.
     * @param permission Izin yang dicek.
     * @return true jika permission valid, false jika tidak.
     */
    public boolean hasPermission(String permission) {
        // Jika admin punya semua hak, cukup periksa apakah permission stringnya valid.
        return permission != null && !permission.trim().isEmpty();
    }

    @Override
    public void validate() throws LogisticsException {
        super.validate(); // Panggil validasi dari kelas User
        // Tidak ada validasi spesifik tambahan untuk AdminUser jika adminLevel dihapus
        // dan tidak ada atribut lain.
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        // Kesamaan hanya berdasarkan ID dari superclass User, karena tidak ada field tambahan.
        User that = (User) obj; // Bisa cast ke User jika hanya membandingkan atribut User
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        // Hanya berdasarkan hashCode dari superclass (yang berbasis ID)
        return super.hashCode();
    }
}