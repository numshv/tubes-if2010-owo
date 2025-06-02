package com.labpro.controller;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class TextInputFieldController extends VBox implements Initializable {

    @FXML
    private Label titleLabel;

    @FXML
    private TextField inputTextField;

    // Properties for customization
    private final StringProperty title = new SimpleStringProperty("Input field");
    private final StringProperty promptText = new SimpleStringProperty("Enter ...");
    private final StringProperty text = new SimpleStringProperty("");
    private final DoubleProperty fieldWidth = new SimpleDoubleProperty(400);
    private final DoubleProperty fieldHeight = new SimpleDoubleProperty(140);

    public TextInputFieldController() {
        loadFXML();
    }

    private void loadFXML() {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/fxml/components/TextInputField.fxml"));
        fxmlLoader.setRoot(this);
        fxmlLoader.setController(this);

        try {
            fxmlLoader.load();
        } catch (IOException exception) {
            throw new RuntimeException("Error loading FXML for CustomInputField", exception);
        }
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Load CSS
        this.getStylesheets().add(getClass().getResource("/css/TextInputField.css").toExternalForm());

        // Bind properties
        titleLabel.textProperty().bind(title);
        inputTextField.promptTextProperty().bind(promptText);
        inputTextField.textProperty().bindBidirectional(text);

        // Bind size properties
        this.prefWidthProperty().bind(fieldWidth);
        this.prefHeightProperty().bind(fieldHeight);
        this.minWidthProperty().bind(fieldWidth.multiply(0.75));
        this.minHeightProperty().bind(fieldHeight.multiply(0.85));

        inputTextField.setFocusTraversable(false); // Prevent initial focus
    }


    private void setupFocusHandling() {
        // Add/remove focused-within style class based on text field focus
        inputTextField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                this.getStyleClass().add("focused-within");
            } else {
                this.getStyleClass().remove("focused-within");
            }
        });
    }

    // Getter and Setter methods for properties

    public String getTitle() {
        return title.get();
    }

    public void setTitle(String title) {
        this.title.set(title);
    }

    public StringProperty titleProperty() {
        return title;
    }

    public String getPromptText() {
        return promptText.get();
    }

    public void setPromptText(String promptText) {
        this.promptText.set(promptText);
    }

    public StringProperty promptTextProperty() {
        return promptText;
    }

    public String getText() {
        return text.get();
    }

    public void setText(String text) {
        this.text.set(text);
    }

    public StringProperty textProperty() {
        return text;
    }

    public double getFieldWidth() {
        return fieldWidth.get();
    }

    public void setFieldWidth(double width) {
        this.fieldWidth.set(width);
    }

    public DoubleProperty fieldWidthProperty() {
        return fieldWidth;
    }

    public double getFieldHeight() {
        return fieldHeight.get();
    }

    public void setFieldHeight(double height) {
        this.fieldHeight.set(height);
    }

    public DoubleProperty fieldHeightProperty() {
        return fieldHeight;
    }

    // Convenience methods
    public TextField getTextField() {
        return inputTextField;
    }

    public Label getTitleLabel() {
        return titleLabel;
    }

    public void clear() {
        inputTextField.clear();
    }

    public void requestFocus() {
        inputTextField.requestFocus();
    }
}