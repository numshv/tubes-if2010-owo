package com.labpro;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

<<<<<<< HEAD
// BUAT NYOBA COURIER DASHBOARD
// public class App extends Application {

//     @Override
//     public void start(Stage primaryStage) throws Exception {
//         // Load the LoginView as the first screen
//         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/SimpleLoginView.fxml"));
//         Parent root = loader.load();

//         // Set up the scene
//         Scene scene = new Scene(root, 1280, 720);
//         primaryStage.setTitle("OWO - Login");
//         primaryStage.setScene(scene);
//         primaryStage.setResizable(false); // Optional: make login window non-resizable
//         primaryStage.centerOnScreen();
//         primaryStage.show();
//     }

//     public static void main(String[] args) {
//         launch(args);
//     }
// }
=======
//// BUAT NYOBA COURIER DASHBOARD
//public class App extends Application {
//
//    @Override
//    public void start(Stage primaryStage) throws Exception {
//        // Load the LoginView as the first screen
//        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/SimpleLoginView.fxml"));
//        Parent root = loader.load();
//
//        // Set up the scene
//        Scene scene = new Scene(root, 1280, 720);
//        primaryStage.setTitle("OWO - Login");
//        primaryStage.setScene(scene);
//        primaryStage.setResizable(false); // Optional: make login window non-resizable
//        primaryStage.centerOnScreen();
//        primaryStage.show();
//    }
//
//    public static void main(String[] args) {
//        launch(args);
//    }
//}
>>>>>>> 395ec94 (refactor: change clock into singleton)


//// BUAT NYOBA SETTINGS VIEW
// public class App extends Application {

//    @Override
//    public void start(Stage primaryStage) throws Exception {
//        // Ganti FXML yang di-load ke SettingsView
//        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/courier/DashboardView.fxml"));
//        Parent root = loader.load();

//        // Set up scene
//        Scene scene = new Scene(root, 1280, 720);
//        primaryStage.setTitle("OWO - Settings (Dev)"); // Judul sementara
//        primaryStage.setScene(scene);

//        // Maksimalkan window agar terlihat bagus
//        primaryStage.setMaximized(true);
//        primaryStage.show();
//    }

//    public static void main(String[] args) {
//        launch(args);
//    }
// }

<<<<<<< HEAD
 public class App extends Application {

     @Override
     public void start(Stage primaryStage) throws Exception {
         // Ganti FXML yang di-load ke SettingsView
         FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/LoginView.fxml"));
         Parent root = loader.load();

         // Set up scene
         Scene scene = new Scene(root, 1280, 720);
         primaryStage.setTitle("OWO");
         primaryStage.setScene(scene);
         primaryStage.setFullScreen(true);
         primaryStage.centerOnScreen();
         primaryStage.show();
     }

     public static void main(String[] args) {
         launch(args);
     }
 }
=======
  public class App extends Application {

      @Override
      public void start(Stage primaryStage) throws Exception {
          // Ganti FXML yang di-load ke SettingsView
          FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/LoginView.fxml"));
          Parent root = loader.load();

          // Set up scene
          Scene scene = new Scene(root, 1280, 720);
          primaryStage.setTitle("OWO");
          primaryStage.setScene(scene);
          primaryStage.setFullScreen(true);
          primaryStage.centerOnScreen();
          primaryStage.show();
      }

      public static void main(String[] args) {
          launch(args);
      }
  }
>>>>>>> 395ec94 (refactor: change clock into singleton)
