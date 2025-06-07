package com.labpro.dto;

import java.time.LocalDate;

import com.labpro.model.enums.Gender;

public class CourierDTO {

    public String name;
    public String username; // <-- TAMBAHKAN FIELD INI
    public Gender gender;
    public String photoPath;
    public LocalDate birthDate;

    // Modifikasi konstruktor untuk menerima username
    public CourierDTO(String name, String username, Gender gender, String photoPath, LocalDate birthDate) {
        this.name = name;
        this.username = username; // <-- TAMBAHKAN INI
        this.gender = gender;
        this.photoPath = photoPath;
        this.birthDate = birthDate;
    }
}