// package com.labpro;

// import com.labpro.datastore.DataStore;

// import javafx.application.Application; // Import adapter
// import javafx.fxml.FXMLLoader;          // Import semua model
// import javafx.scene.Parent;
// import javafx.scene.Scene;
// import javafx.stage.Stage;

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
package com.labpro;

import com.labpro.datastore.DataStore;
import com.labpro.datastore.JsonDataStoreAdapter; // Import adapter
import com.labpro.model.entity.Courier;          // Import semua model
import com.labpro.model.entity.Parcel;
import com.labpro.model.entity.Shipment;
import com.labpro.model.user.User;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        
        // ---- REGISTRASI ADAPTER ----
        DataStore dataStore = DataStore.getInstance();
        
        // Daftarkan adapter untuk setiap tipe data yang ingin Anda muat dari JSON
        dataStore.registerAdapter(Parcel.class, new JsonDataStoreAdapter<>(Parcel.class));
        dataStore.registerAdapter(Courier.class, new JsonDataStoreAdapter<>(Courier.class));
        dataStore.registerAdapter(Shipment.class, new JsonDataStoreAdapter<>(Shipment.class));
        dataStore.registerAdapter(User.class, new JsonDataStoreAdapter<>(User.class));
        
        // Setelah adapter terdaftar, sekarang loadAll() akan bekerja
        dataStore.loadAll();

        // Lanjutkan dengan memuat UI seperti biasa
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
