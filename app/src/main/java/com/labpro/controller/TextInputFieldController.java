package com.labpro.controller;

import java.net.URL;
import java.util.ResourceBundle;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;

public class TextInputFieldController implements Initializable {

    @FXML
    public TextField textInputField;

    @FXML
    private StackPane textInputContainer;


    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize the searchbar
        setupTextInputField();

        // Ensure the TextField starts unfocused to show placeholder
        textInputField.setFocusTraversable(false);

        // Set focus traversable back to true after a short delay
        javafx.application.Platform.runLater(() -> {
            textInputField.setFocusTraversable(true);
        });


        textInputField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                textInputContainer.getStyleClass().remove("unfocused");
                if (!textInputContainer.getStyleClass().contains("focused")) {
                    textInputContainer.getStyleClass().add("focused");
                }
            } else {
                textInputContainer.getStyleClass().remove("focused");
                if (!textInputContainer.getStyleClass().contains("unfocused")) {
                    textInputContainer.getStyleClass().add("unfocused");
                }
            }
        });
    }

    private void setupTextInputField() {
        // Add event handlers for search field
        textInputField.setOnKeyReleased(this::handleKeyReleased);

        // Focus and blur events for styling
        textInputField.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                // Field is focused
                onTextInputFieldFocused();
            } else {
                // Field lost focus
                onTextInputFieldBlurred();
            }
        });
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        String inputText = textInputField.getText();

        // TODO: Masih search tolong ganti
        if (event.getCode().toString().equals("ENTER")) {
            performSearch(inputText);
        }
    }


    private void onTextInputFieldFocused() {
        textInputContainer.getStyleClass().remove("unfocused");
        if (!textInputContainer.getStyleClass().contains("focused")) {
            textInputContainer.getStyleClass().add("focused");
        }
    }

    private void onTextInputFieldBlurred() {
        textInputContainer.getStyleClass().remove("focused");
        if (!textInputContainer.getStyleClass().contains("unfocused")) {
            textInputContainer.getStyleClass().add("unfocused");
        }
    }

    // TODO: ganti
    private void performSearch(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            System.out.println("Empty search query");
            return;
        }

        System.out.println("Performing search for: " + searchText);

        // Implement your search logic here
        // This could involve:
        // - Filtering data in a table
        // - Calling a search service
        // - Updating UI components
        // - etc.
    }

    // Public methods for external access
    public String getInputText() {
        return textInputField.getText();
    }

    public void setInputText(String text) {
        textInputField.setText(text);
    }

    public void clearInputText() {
        textInputField.clear();
    }

    public void focusTextInputField() {
        textInputField.requestFocus();
    }

    public void setPromptText(String prompt) {
        if (textInputField != null) {
            textInputField.setPromptText(prompt);
        }
    }

    public TextField getTextInputField() {
        return textInputField;
    }
}