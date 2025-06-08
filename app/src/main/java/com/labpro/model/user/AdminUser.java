package com.labpro.model.user;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.labpro.exception.LogisticsException;
import com.labpro.exception.ValidationException;
import com.labpro.model.enums.UserRole;

public class AdminUser extends User {

    public static final String FIXED_ADMIN_ID = "AD0001";

    /**
     * Konstruktor kosong ini WAJIB ada agar library JSON bisa membuat objek
     * saat membaca file users.json.
     */
    public AdminUser() {
        super();
        this.id = FIXED_ADMIN_ID;
        this.role = UserRole.ADMIN;
    }

    /**
     * Konstruktor untuk membuat AdminUser secara programatik.
     * @param username Username untuk admin.
     */
    public AdminUser(String username) {
        super(FIXED_ADMIN_ID, username, UserRole.ADMIN);
    }

    // Getter untuk JSON serialization dengan nama field yang konsisten
    @JsonProperty("role")
    public String getRoleForJson() {
        return this.role != null ? this.role.name() : null;
    }

    // Setter untuk JSON deserialization
    @JsonProperty("role")
    public void setRoleFromJson(String roleName) {
        if (roleName != null) {
            this.role = UserRole.valueOf(roleName);
        }
    }

    // Override getter role untuk tetap menggunakan enum
    @Override
    @JsonIgnore
    public UserRole getRole() {
        return this.role;
    }

    public boolean hasPermission(String permission) {
        return permission != null && !permission.trim().isEmpty();
    }

    @Override
    public void validate() throws LogisticsException {
        super.validate();
        if (!FIXED_ADMIN_ID.equals(this.getId())) {
            throw new ValidationException("AdminUser ID is invalid. Expected: " + FIXED_ADMIN_ID + ", Got: " + this.getId());
        }
        if (this.getRole() != UserRole.ADMIN) {
            throw new ValidationException("AdminUser role must be ADMIN.");
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User that = (User) obj;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }
}