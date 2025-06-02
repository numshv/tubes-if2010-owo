package com.labpro.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import java.util.function.Consumer;

public class TipeFilter {

    @FXML
    private ComboBox<String> tipeFilterComboBox;

    private Consumer<String> onFilterChangeCallback;

    @FXML
    public void initialize() {
        tipeFilterComboBox.setItems(FXCollections.observableArrayList(
                "Domestic", "International"
        ));
        tipeFilterComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (onFilterChangeCallback != null) {
                onFilterChangeCallback.accept(newVal);
            }
        });
    }

    public void setOnFilterChanged(Consumer<String> callback) {
        this.onFilterChangeCallback = callback;
    }

    public String getSelectedTipe() {
        return tipeFilterComboBox.getValue();
    }

    public void clearSelection() {
        tipeFilterComboBox.getSelectionModel().clearSelection();
    }
}