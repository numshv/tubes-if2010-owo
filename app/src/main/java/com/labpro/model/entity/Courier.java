package com.labpro.model.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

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

    public getName() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getGender() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getBirthDate() {
        // TODO: Implementasi metode ini
        return null;
    }

    public getPhotoPath() {
        // TODO: Implementasi metode ini
        return null;
    }

    public isActive() {
        // TODO: Implementasi metode ini
        return null;
    }

    public setActive(boolean active) {
        // TODO: Implementasi metode ini
        return null;
    }

    public softDelete() {
        // TODO: Implementasi metode ini
        return null;
    }

    public validate() {
        // TODO: Implementasi metode ini
        return null;
    }
}
