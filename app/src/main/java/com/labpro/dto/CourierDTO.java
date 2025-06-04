package com.labpro.dto;

import java.time.LocalDate;

import com.labpro.model.enums.Gender;

public class CourierDTO {

    public String name;
    public Gender gender;
    public String photoPath;
    public LocalDate birthDate;

    public CourierDTO(String name, Gender gender, String photoPath, LocalDate birthDate) {
        this.name = name;
        this.gender = gender;
        this.photoPath = photoPath;
        this.birthDate = birthDate;
    }
}
