package com.labpro.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

import com.labpro.model.base.*;
import com.labpro.model.enums.Gender;

public class Courier implements Model, SoftDeletable {

    private String id;
    private String name;
    private Gender gender;
    private String photoPath;
    private LocalDate birthDate;
    private boolean isActive;
    private LocalDateTime deletedAt;

    public Courier() {
        // TODO: Implementasi konstruktor default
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

    public boolean isActive() {
        return this.isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public void softDelete() {
		this.isActive = false;
		this.deletedAt = LocalDateTime.now();
    }

    public void validate() {
        // TODO: Implementasi metode ini
    }

    @Override
    public boolean equals(Object o) {
		// TODO: Implementasi metode equal
		return false;
	}

    @Override
    public int hashCode() {
		return Objects.hash(id);
	}
}
