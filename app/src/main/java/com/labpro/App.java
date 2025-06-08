package com.labpro;

import com.labpro.datastore.DataStore;
import com.labpro.exception.DataStoreException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Bagian ini hanya fokus untuk menampilkan UI awal
        System.out.println("FAAAAAAAAAAAA");
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/auth/LoginView.fxml"));
        System.out.println("FAAAAAAAAAAAA");
        Parent root = loader.load();
        
        System.out.println("FAAAAAAAAAAAA");
        Scene scene = new Scene(root, 1280, 720);
        primaryStage.setTitle("OWO");
        primaryStage.setScene(scene);
        primaryStage.setFullScreen(true);
        primaryStage.centerOnScreen();
        System.out.println("FAAAAAAAAAAAA");
        // --- INI BAGIAN PENTINGNYA ---
        // Menambahkan aksi untuk menyimpan data saat window ditutup
        primaryStage.setOnCloseRequest(event -> {
            System.out.println("Menyimpan data sebelum keluar...");
            try {
                DataStore.getInstance().save("json");
                System.out.println("Data berhasil disimpan.");
            } catch (DataStoreException e) {
                System.err.println("Gagal menyimpan data saat keluar aplikasi.");
                e.printStackTrace();
            }
        });
        
        primaryStage.show();
    }
    
    // Tidak perlu ada metode main() di sini, tapi jika ada juga tidak masalah.
    // public static void main(String[] args) {
    //     launch(args);
    // }
}