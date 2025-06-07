package com.labpro.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

<<<<<<< Updated upstream
=======
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.labpro.datastore.DataStore;
>>>>>>> Stashed changes
import com.labpro.exception.CourierException;
import com.labpro.model.base.Model;
import com.labpro.model.base.SoftDeletable;
import com.labpro.model.enums.Gender;

public class Courier implements Model, SoftDeletable {

    private String id;
    private String name;
    private Gender gender;
    private String photoPath;
    private LocalDate birthDate;
    private boolean isActive;
    private LocalDateTime deletedAt;
    // private static int count = 0; // This was unused

    // Sequence for Courier entity ID (prefix "CR")
    private static long courierEntityIdSequence = 0;

<<<<<<< Updated upstream
    /**
     * Generates the next ID for a Courier entity.
     * Format: CRXXXX (where XXXX is a 4-digit base-36 number).
     * @return The generated courier entity ID.
     */
=======
    @JsonProperty("isActive")
    private boolean isActive;

    private String userId;
    @JsonIgnore
    private User user;

>>>>>>> Stashed changes
    private static synchronized String generateNextCourierEntityId() {
        courierEntityIdSequence++;
        String sequencePart = Long.toString(courierEntityIdSequence, 36).toUpperCase();
        if (courierEntityIdSequence > 1679615) { // 36^4 - 1
            throw new IllegalStateException("Courier Entity ID sequence has exceeded the 4-digit base-36 limit.");
        }
        String paddedSequence = String.format("%4s", sequencePart).replace(' ', '0');
        return "CR" + paddedSequence;
    }

    public Courier() {
        this.id = generateNextCourierEntityId(); // Use the new "CR" ID generator
        this.isActive = true;
        this.deletedAt = null;
    }

    public Courier(String name, Gender gender, LocalDate birthDate, String photoPath) throws CourierException {
        this(); // Calls the default constructor which now sets the "CR" ID
        this.name = name;
        this.gender = gender;
        this.birthDate = birthDate;
        this.photoPath = (photoPath == null || photoPath.trim().isEmpty()) ? null : photoPath.trim();
        this.validate();
    }

<<<<<<< Updated upstream
    // This method was present but empty and not standard for ID generation.
    // It's replaced by generateNextCourierEntityId() and direct assignment in constructor.
    // private static String generateId() {
    // return "";
    // }

	@Override
	public String getId() {
		return this.id;
	}
=======
    @Override
    public void initializeObject(){
        this.user = DataStore.getInstance().getRepository(User.class).findById(this.userId).orElse(null);
    }

    @Override
    public String getId() {
        return this.id;
    }
>>>>>>> Stashed changes

    public String getName() {
        return this.name;
    }

    public Gender getGender() {
        return this.gender;
    }

    public LocalDate getBirthDate() {
        return this.birthDate;
    }

    public String getPhotoPath() {
        return this.photoPath;
    }

	@Override
    public boolean isActive() {
        return this.isActive;
    }

	@Override
    public void setActive(boolean active) {
        this.isActive = active;
    }

	@Override
    public void softDelete() {
		this.isActive = false;
		this.deletedAt = LocalDateTime.now();
    }

	@Override
	public LocalDateTime getDeletedAt() {
		return this.deletedAt;
	}

    public void setGender(Gender gender) {
        if (gender == null) {
            throw new IllegalArgumentException("Courier gender cannot be null.");
        }
        this.gender = gender;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = (photoPath == null || photoPath.trim().isEmpty()) ? null : photoPath.trim();
    }

    public void setBirthDate(LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Courier birth date cannot be null.");
        }
        if (birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Courier birth date cannot be in the future.");
        }
        this.birthDate = birthDate;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public void validate() throws CourierException {
        if (this.id == null || this.id.trim().isEmpty()) {
            throw new CourierException("Courier ID cannot be null or empty");
        }
        // Validate the "CR" prefix and format for Courier entity ID
        if (!this.id.matches("^CR[0-9A-Z]{4}$")) {
            throw new CourierException("Courier ID is invalid: " + this.id + ". Expected format: CRXXXX.");
        }

        if (this.name == null || this.name.trim().isEmpty()) {
            throw new CourierException("Courier name cannot be null or empty");
        }

        if (this.name.trim().length() < 3) {
            throw new CourierException("Courier name must be at least 3 characters long");
        }

        if (this.gender == null) {
            throw new CourierException("Courier gender cannot be null");
        }

        if (this.birthDate == null) {
            throw new CourierException("Courier birth date cannot be null");
        }
        if (this.birthDate.isAfter(LocalDate.now())) {
            throw new CourierException("Courier birth date cannot be in the future");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Courier courier = (Courier) o;
        return Objects.equals(id, courier.id);
    }

    @Override
    public int hashCode() {
		return Objects.hash(id);
	}

    /**
     * Initializes the courier entity ID sequence.
     * Useful for setting the sequence based on existing data, for example, from a database.
     * @param highestCurrentSequence The highest sequence number currently in use.
     */
    public static synchronized void initializeCourierEntityIdSequence(long highestCurrentSequence) {
        courierEntityIdSequence = highestCurrentSequence;
    }
}