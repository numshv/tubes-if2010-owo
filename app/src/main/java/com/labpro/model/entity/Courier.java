package com.labpro.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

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
    private static int count = 0;

    public Courier() {
        this.id = UUID.randomUUID().toString();
        this.isActive = true;
        this.deletedAt = null;
    }

    public Courier(String name, Gender gender, LocalDate birthDate, String photoPath) throws CourierException {
        this();
        this.name = name;
        this.gender = gender;
        this.birthDate = birthDate;
        this.photoPath = (photoPath == null || photoPath.trim().isEmpty()) ? null : photoPath.trim();
        this.validate();
    }

    private static String generateId() {
        
        return "";
    }

	@Override
	public String getId() {
		return this.id;
	}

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

    // Di dalam kelas Courier.java
    public void setName(String name) {
        this.name = name;
    }

    @Override
    public void validate() throws CourierException {
        if (this.id == null || this.id.trim().isEmpty()) {
            throw new CourierException("Courier ID cannot be null or empty");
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

		// NOTE: Bisa valid kah?
        // if (this.photoPath != null && !this.photoPath.trim().isEmpty()) {
        //     if (!this.photoPath.toLowerCase().matches(".*\\.(jpg|jpeg|png)$")) {
        //         throw new CourierException("COURIER_PHOTO_FORMAT_INVALID", "Format foto tidak valid (harus JPG/PNG).");
        //     }
        // }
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
}
