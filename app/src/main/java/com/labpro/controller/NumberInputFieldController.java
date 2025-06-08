package com.labpro.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.util.ResourceBundle;

public class NumberInputFieldController implements Initializable {

    @FXML
    private TextField numberInputField;

    @FXML
    private StackPane numberInputContainer;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupNumberField();

        numberInputField.setFocusTraversable(false);
        javafx.application.Platform.runLater(() -> numberInputField.setFocusTraversable(true));

        numberInputField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                numberInputContainer.getStyleClass().remove("unfocused");
                if (!numberInputContainer.getStyleClass().contains("focused")) {
                    numberInputContainer.getStyleClass().add("focused");
                }
            } else {
                numberInputContainer.getStyleClass().remove("focused");
                if (!numberInputContainer.getStyleClass().contains("unfocused")) {
                    numberInputContainer.getStyleClass().add("unfocused");
                }
            }
        });
    }

    private void setupNumberField() {
        numberInputField.addEventFilter(KeyEvent.KEY_TYPED, event -> {
            String character = event.getCharacter();
            if (!character.matches("[0-9]")) {
                event.consume(); // Reject non-digit input
            }
        });

        numberInputField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                onNumberFieldFocused();
            } else {
                onNumberFieldBlurred();
            }
        });
    }

    private void onNumberFieldFocused() {
        numberInputContainer.getStyleClass().remove("unfocused");
        if (!numberInputContainer.getStyleClass().contains("focused")) {
            numberInputContainer.getStyleClass().add("focused");
        }
    }

    private void onNumberFieldBlurred() {
        numberInputContainer.getStyleClass().remove("focused");
        if (!numberInputContainer.getStyleClass().contains("unfocused")) {
            numberInputContainer.getStyleClass().add("unfocused");
        }
    }

    // Optional public access methods
    public String getNumberText() {
        return numberInputField.getText();
    }

    public void setNumberText(String text) {
        numberInputField.setText(text);
    }

    public void clearNumberText() {
        numberInputField.clear();
    }

    public void focusNumberField() {
        numberInputField.requestFocus();
    }
}
