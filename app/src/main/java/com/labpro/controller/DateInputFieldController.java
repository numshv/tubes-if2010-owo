package com.labpro.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.DatePicker;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class DateInputFieldController implements Initializable {

    @FXML
    private DatePicker datePickerField;

    @FXML
    private StackPane dateInputContainer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Ensure the DatePicker starts unfocused to show prompt
        datePickerField.setFocusTraversable(false);

        // Reset focus traversable after initial load
        javafx.application.Platform.runLater(() -> datePickerField.setFocusTraversable(true));

        datePickerField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                dateInputContainer.getStyleClass().remove("unfocused");
                if (!dateInputContainer.getStyleClass().contains("focused")) {
                    dateInputContainer.getStyleClass().add("focused");
                }
            } else {
                dateInputContainer.getStyleClass().remove("focused");
                if (!dateInputContainer.getStyleClass().contains("unfocused")) {
                    dateInputContainer.getStyleClass().add("unfocused");
                }
            }
        });
    }

    // Public utility methods
    public LocalDate getSelectedDate() {
        return datePickerField.getValue();
    }

    public void setSelectedDate(LocalDate date) {
        datePickerField.setValue(date);
    }

    public void clearDate() {
        datePickerField.setValue(null);
    }

    public void focusDateInputField() {
        datePickerField.requestFocus();
    }
}
