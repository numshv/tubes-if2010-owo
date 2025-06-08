package com.labpro.dto;

import java.time.LocalDate;

import com.labpro.model.enums.Gender;

public class CourierDTO {

    public String name;
    public String username;
    public Gender gender;
    public String photoPath;
    public LocalDate birthDate;
    public String nomorTelepon; // Field untuk nomor telepon

    // Hanya gunakan SATU konstruktor ini yang menerima SEMUA data
    public CourierDTO(String name, String username, Gender gender, String photoPath, LocalDate birthDate, String nomorTelepon) {
        this.name = name;
        this.username = username;
        this.gender = gender;
        this.photoPath = photoPath;
        this.birthDate = birthDate;
        this.nomorTelepon = nomorTelepon; // Pastikan nomor telepon diinisialisasi
    }
}