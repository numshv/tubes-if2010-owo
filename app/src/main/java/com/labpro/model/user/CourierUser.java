package com.labpro.model.user;

import java.util.Objects;

import com.labpro.exception.LogisticsException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Shipment; // Assuming this is used by getAssignedShipments
import com.labpro.model.enums.UserRole;

public class CourierUser extends User {

    private Courier courierProfile;

    // The ID generation (CRXXXX) is now moved to Courier.java
    // private static long courierIdSequence = 0; // Removed
    // private static synchronized String generateNextCourierId() { ... } // Removed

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

    public Courier getCourierProfile() {
        return this.courierProfile;
    }

    public void setCourierProfile(Courier courierProfile) {
        if (courierProfile == null) {
            throw new IllegalArgumentException("Courier profile cannot be set to null.");
        }
        this.courierProfile = courierProfile;
    }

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
        // Optional: validate the courierProfile object itself
        // try {
        //     this.courierProfile.validate();
        // } catch (com.labpro.exception.CourierException e) { // Assuming CourierException is the correct type
        //     throw new ValidationException("Associated courier profile is invalid: " + e.getMessage(), e);
        // }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        // If equality is based on ID only (as in User class), cast to User
        // If specific CourierUser fields are also part of equality, cast to CourierUser
        // For consistency with User's equals (which is abstract and relies on subclasses)
        // and AdminUser's equals (which only checks ID), we'll keep ID check.
        // However, if courierProfile should also be part of equality for CourierUser:
        // CourierUser that = (CourierUser) obj;
        // return Objects.equals(getId(), that.getId()) &&
        // Objects.equals(courierProfile, that.courierProfile);
        // Sticking to ID-based equality for now to align with AdminUser's override.
        User that = (User) obj;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        // If equals checks only ID, hashCode should also be based on ID.
        // return Objects.hash(super.hashCode(), courierProfile); // If courierProfile included in equals
        return super.hashCode(); // Relies on User's hashCode which uses ID
    }

    // This method is no longer needed here as ID generation for CR is in Courier.java
    // public static synchronized void initializeCourierIdSequence(long highestCurrentSequence) {
    //     courierIdSequence = highestCurrentSequence;
    // }
}