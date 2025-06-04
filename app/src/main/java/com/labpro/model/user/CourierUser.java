package com.labpro.model.user;

import java.util.Objects;

import com.labpro.exception.LogisticsException;
import com.labpro.exception.ValidationException;
import com.labpro.model.entity.Courier;
import com.labpro.model.entity.Shipment;
import com.labpro.model.enums.UserRole;

public class CourierUser extends User {

    private Courier courierProfile;

    private static long courierIdSequence = 0;

    private static synchronized String generateNextCourierId() {
        courierIdSequence++;
        String sequencePart = Long.toString(courierIdSequence, 36).toUpperCase();
        if (courierIdSequence > 1679615) { // 36^4 - 1
            throw new IllegalStateException("CourierUser ID sequence has exceeded the 4-digit base-36 limit.");
        }
        String paddedSequence = String.format("%4s", sequencePart).replace(' ', '0');
        return "CR" + paddedSequence;
    }

    public CourierUser(String username, Courier courierProfile) {
        // Memanggil konstruktor User yang menerima ID secara eksplisit
        super(generateNextCourierId(), username, UserRole.COURIER);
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
        super.validate(); // Panggil validasi dasar dari User
        if (this.getId() == null || !this.getId().matches("^CR[0-9A-Z]{4}$")) {
            throw new ValidationException("CourierUser ID is invalid: " + this.getId() + ". Expected format: CRXXXX.");
        }
        if (this.getRole() != UserRole.COURIER) {
            throw new ValidationException("CourierUser role must be COURIER.");
        }
        if (this.courierProfile == null) {
            throw new ValidationException("Courier profile cannot be null for a CourierUser.");
        }
        // Opsional: validasi objek courierProfile itu sendiri
        // try {
        // this.courierProfile.validate();
        // } catch (com.labpro.exception.CourierException e) {
        // throw new ValidationException("Associated courier profile is invalid: " + e.getUserMessage(), e);
        // }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CourierUser that = (CourierUser) obj;
        return Objects.equals(getId(), that.getId()) &&
               Objects.equals(courierProfile, that.courierProfile);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), courierProfile);
    }

    public static synchronized void initializeCourierIdSequence(long highestCurrentSequence) {
        courierIdSequence = highestCurrentSequence;
    }
}