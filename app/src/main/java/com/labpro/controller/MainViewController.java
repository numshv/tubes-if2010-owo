package com.labpro.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.BorderPane;
import javafx.scene.Parent;

public class MainViewController {
    @FXML
    private BorderPane mainRoot;

    public void setView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            mainRoot.setCenter(view); // or setTop, setBottom, etc.
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
