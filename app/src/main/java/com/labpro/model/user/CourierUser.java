package com.labpro.model.user;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.labpro.exception.LogisticsException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.UserRole;

public class CourierUser extends User {

    @JsonIgnore
    private Courier courierProfile;

    public CourierUser() {
        super(); // Memanggil konstruktor superclass
        this.role = UserRole.COURIER; // Pastikan role di-set dengan benar
    }

    public CourierUser(String username, Courier courierProfile) {
        super(username, UserRole.COURIER);
        if (courierProfile == null) {
            throw new IllegalArgumentException("Courier profile cannot be null during CourierUser construction.");
        }
        this.courierProfile = courierProfile;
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

    @JsonIgnore
    public Courier getCourierProfile() {
        return this.courierProfile;
    }

    public void setCourierProfile(Courier courierProfile) {
        if (courierProfile == null) {
            throw new IllegalArgumentException("Courier profile cannot be set to null.");
        }
        this.courierProfile = courierProfile;
    }

    @JsonIgnore
    public Shipment getAssignedShipments() {
        // TODO: Implementasi metode ini
        System.out.println("TODO: Implement getAssignedShipments for CourierUser " + getUsername());
        return null;
    }

    @Override
    public void validate() throws LogisticsException {
        super.validate(); // Call base User validation (checks for null/empty username, min length, role)

        // Validate CourierUser ID format (now expects "US" prefix from User class)
        // The User.validate() doesn't enforce prefix, but User.generateNextGeneralUserId() creates "USXXXX"
        if (this.getId() == null || !this.getId().matches("^US[0-9A-Z]{4}$")) {
            throw new ValidationException("CourierUser ID is invalid: " + this.getId() + ". Expected format: USXXXX.");
        }

        if (this.getRole() != UserRole.COURIER) {
            // This check is also in User's constructor and super.validate(), but good for defense.
            throw new ValidationException("CourierUser role must be COURIER.");
        }
        if (this.courierProfile == null) {
            throw new ValidationException("Courier profile cannot be null for a CourierUser.");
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
        return super.hashCode(); // Relies on User's hashCode which uses ID
    }
}