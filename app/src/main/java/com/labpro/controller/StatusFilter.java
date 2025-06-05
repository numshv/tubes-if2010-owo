package com.labpro.controller;

import java.util.function.Consumer;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;

public class StatusFilter {

    @FXML
    private ComboBox<String> statusFilterComboBox;

    private Consumer<String> onFilterChangeCallback;

    @FXML
    public void initialize() {
        statusFilterComboBox.setItems(FXCollections.observableArrayList(
                "All", "Waiting Courier", "Shipped", "Arrived", "Failed"
        ));
        
        statusFilterComboBox.setValue("All");

        statusFilterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (onFilterChangeCallback != null) {
                onFilterChangeCallback.accept(newVal);
            }
        });
    }

    public void setOnFilterChanged(Consumer<String> callback) {
        this.onFilterChangeCallback = callback;
    }

    public String getSelectedStatus() {
        return statusFilterComboBox.getValue();
    }

    public void clearSelection() {
        statusFilterComboBox.getSelectionModel().clearSelection();
    }
}