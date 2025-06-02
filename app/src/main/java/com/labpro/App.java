package com.labpro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the LoginView as the first screen
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/LoginView.fxml"));
        Parent root = loader.load();

        // Set up the scene
        Scene scene = new Scene(root, 1280, 720);
        primaryStage.setTitle("OWO - Login");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false); // Optional: make login window non-resizable
        primaryStage.centerOnScreen();
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}