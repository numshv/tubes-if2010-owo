package com.labpro.controller;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;

public class UserProfileViewController implements Initializable {

    @FXML private TextInputFieldController usernameFieldController;
    @FXML private TextInputFieldController fullNameFieldController;
    @FXML private TextInputFieldController phoneFieldController;
    @FXML private DateInputFieldController birthDateFieldController;

    @FXML private ComboBox<String> genderComboBox;
    @FXML private Button uploadButton;
    @FXML private Button saveButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        genderComboBox.setItems(FXCollections.observableArrayList("MALE", "FEMALE"));
        genderComboBox.setPromptText("Pilih...");

        if (usernameFieldController != null) {
            usernameFieldController.setPromptText("cth: johndoe"); // Menggunakan setter
            // atau usernameFieldController.textInputField.setPromptText("cth: johndoe"); // Jika field public
            usernameFieldController.setInputText("M. Edo. R.");
        }
        if (fullNameFieldController != null) {
            fullNameFieldController.setPromptText("cth: John Doe"); // Menggunakan setter
            fullNameFieldController.setInputText("Muhammad Edo Riansyah");
        }
        if (phoneFieldController != null) {
            phoneFieldController.setPromptText("cth: +628123456789"); // Menggunakan setter
            phoneFieldController.setInputText("+62-82-82-82");
        }
        if (birthDateFieldController != null) {
            birthDateFieldController.setPromptText("Pilih tanggal"); // Menggunakan setter
            // atau birthDateFieldController.datePickerField.setPromptText("Pilih tanggal"); // Jika field public
            birthDateFieldController.setSelectedDate(LocalDate.of(2005, 4, 27));
        }
    }

    @FXML
    void handleUploadAction(ActionEvent event) {
        System.out.println("Upload button clicked!");
    }

    @FXML
    void handleSaveAction(ActionEvent event) {
        System.out.println("Save button clicked!");
        String username = usernameFieldController.getInputText();
        String fullName = fullNameFieldController.getInputText();
        String phone = phoneFieldController.getInputText();
        LocalDate birthDate = birthDateFieldController.getSelectedDate();
        String gender = genderComboBox.getValue();

        System.out.println("Username: " + username);
        System.out.println("Full Name: " + fullName);
        System.out.println("Phone: " + phone);
        System.out.println("Birth Date: " + birthDate);
        System.out.println("Gender: " + gender);
    }
}