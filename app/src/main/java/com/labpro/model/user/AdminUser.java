package com.labpro.model.user;

import java.util.Objects;

import com.labpro.exception.LogisticsException;
import com.labpro.exception.ValidationException;
import com.labpro.model.enums.UserRole;

public class AdminUser extends User {

    public static final String FIXED_ADMIN_ID = "AD0001";

    /**
     * Konstruktor untuk AdminUser.
     * Admin hanya ada satu dengan ID tetap "AD0001".
     * @param username Username untuk admin, tidak boleh null atau kosong.
     */
    public AdminUser(String username) {
        // Memanggil konstruktor User yang menerima ID secara eksplisit
        super(FIXED_ADMIN_ID, username, UserRole.ADMIN);
    }

    public boolean hasPermission(String permission) {
        return permission != null && !permission.trim().isEmpty();
    }

    @Override
    public void validate() throws LogisticsException {
        super.validate(); // Panggil validasi dasar dari User
        if (!FIXED_ADMIN_ID.equals(this.getId())) {
            throw new ValidationException("AdminUser ID is invalid. Expected: " + FIXED_ADMIN_ID + ", Got: " + this.getId());
        }
        // Pastikan juga role adalah ADMIN (meskipun sudah di-set di constructor)
        if (this.getRole() != UserRole.ADMIN) {
            throw new ValidationException("AdminUser role must be ADMIN.");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User that = (User) obj; // Cukup cast ke User jika kesamaan hanya berdasarkan ID
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}