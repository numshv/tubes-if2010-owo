package com.labpro.controller;

import java.io.IOException; // Pastikan import Parcel sudah benar
import java.util.function.UnaryOperator;

import com.labpro.dto.ParcelDTO;
import com.labpro.exception.LogisticsException;
import com.labpro.exception.ParcelException;
import com.labpro.model.entity.Dimension3D;
import com.labpro.model.entity.Parcel;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader; // Jika Anda menambahkan Label untuk judul
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;


public class EditParcelModalController {

    @FXML private AnchorPane rootPane; // atau tipe root elemen lainnya
    @FXML private Button closeButton;
    @FXML private TextField tipeField;
    @FXML private TextField panjangField;
    @FXML private TextField lebarField;
    @FXML private TextField tinggiField;
    @FXML private TextField beratField;
    @FXML private Button saveButton; // Jika Anda mengganti fx:id dari addButton
    // @FXML private Label modalTitleLabel; // Jika Anda menambahkan label judul di FXML

    private Parcel parcelToEdit;
    private boolean changesMade = false; // Untuk menandakan apakah ada perubahan yang disimpan

    private ParcelController parcelController;

    @FXML
    public void initialize() {
        // Terapkan TextFormatter untuk field angka seperti di AddParcelModalController
        UnaryOperator<TextFormatter.Change> numberFilter = change -> {
            String newText = change.getControlNewText();
            if (newText.matches("-?([0-9]*[.])?[0-9]*") || newText.isEmpty()) {
                return change;
            }
            return null;
        };

        panjangField.setTextFormatter(new TextFormatter<>(numberFilter));
        lebarField.setTextFormatter(new TextFormatter<>(new UnaryOperator<TextFormatter.Change>() {
            @Override
            public TextFormatter.Change apply(TextFormatter.Change change) {
                String newText = change.getControlNewText();
                if (newText.matches("-?([0-9]*[.])?[0-9]*") || newText.isEmpty()) {
                    return change;
                }
                return null;
            }
        }));
        tinggiField.setTextFormatter(new TextFormatter<>(numberFilter));
        beratField.setTextFormatter(new TextFormatter<>(numberFilter));

        if (saveButton != null) {
            saveButton.setText("Simpan Perubahan");
        }
    }

    public void setParcelController(ParcelController parcelController) {
        this.parcelController = parcelController;
    }

    public void loadParcelData(Parcel parcel) {
        this.parcelToEdit = parcel;
        if (parcel == null) {
            System.err.println("Parcel to edit is null.");
            // Mungkin tutup modal atau tampilkan error
            return;
        }

//         if (modalTitleLabel != null) {
//             modalTitleLabel.setText("Edit Parcel #" + parcel.getId());
//         }

        tipeField.setText(parcel.getItemType());
        beratField.setText(String.valueOf(parcel.getWeight()));

        Dimension3D dims = parcel.getDimensions();
        if (dims != null) {
            panjangField.setText(String.valueOf(dims.getLength()));
            lebarField.setText(String.valueOf(dims.getWidth()));
            tinggiField.setText(String.valueOf(dims.getHeight()));
        } else {
            // Kosongkan jika tidak ada data dimensi
            panjangField.clear();
            lebarField.clear();
            tinggiField.clear();
        }
    }

    @FXML
    void handleEditAction(ActionEvent event) {
        String tipe = tipeField.getText().trim();
        String panjangStr = panjangField.getText().trim();
        String lebarStr = lebarField.getText().trim();
        String tinggiStr = tinggiField.getText().trim();
        String beratStr = beratField.getText().trim();

        if (tipe.isEmpty() || panjangStr.isEmpty() || lebarStr.isEmpty() || tinggiStr.isEmpty() || beratStr.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Input Tidak Lengkap", "Semua field harus diisi!");
            return;
        }

        try {
            boolean confirmed = showEditConfirmationModal();
            if (!confirmed) {
                System.out.println("Update dibatalkan oleh pengguna.");
                return;
            }
            double panjang = Double.parseDouble(panjangStr);
            double lebar = Double.parseDouble(lebarStr);
            double tinggi = Double.parseDouble(tinggiStr);
            double berat = Double.parseDouble(beratStr);

            ParcelDTO updatedDTO = new ParcelDTO(panjang, lebar, tinggi, berat, tipe);

            // Panggil business logic controller untuk melakukan update
            parcelController.updateParcel(parcelToEdit.getId(), updatedDTO);
            
            // Tandai bahwa perubahan berhasil dilakukan
            changesMade = true;
            
            showAlert(Alert.AlertType.INFORMATION, "Sukses", "Perubahan pada parsel #" + parcelToEdit.getId() + " berhasil disimpan di memori.");
            
            closeModal(event);

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Format Salah", "Input dimensi dan berat harus berupa angka yang valid!");
        } catch (LogisticsException e) {
            showAlert(Alert.AlertType.ERROR, "Gagal Memperbarui", "Terjadi kesalahan: " + e.getUserMessage());
        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR, "Error UI", "Gagal memuat dialog konfirmasi.");
        }
    }

    private boolean showEditConfirmationModal() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/confirmation/EditConfirmationModal.fxml"));
        Parent confirmationRoot = loader.load();

        EditConfirmationModalController controller = loader.getController();
        controller.setDialogData(
            "Edit", 
            "Are you sure about this action?", 
            "/assets/icons/edit_icon_yellow.png");

        Stage confirmationStage = new Stage();
        confirmationStage.initModality(Modality.APPLICATION_MODAL);
        confirmationStage.initOwner((Stage) rootPane.getScene().getWindow());
        confirmationStage.initStyle(StageStyle.TRANSPARENT);

        Scene confirmationScene = new Scene(confirmationRoot);
        confirmationScene.setFill(null);
        confirmationStage.setScene(confirmationScene);

        controller.setStage(confirmationStage); // Berikan referensi stage ke controller modal konfirmasi

        confirmationStage.showAndWait();
        return controller.isConfirmed();
    }

    @FXML
    void handleCloseAction(ActionEvent event) {
        changesMade = false; // Tidak ada perubahan jika ditutup manual
        closeModal(event);
    }

    private void closeModal(ActionEvent event) {
        Node source = (Node) event.getSource();
        Stage stage = (Stage) source.getScene().getWindow();
        stage.close();
    }

    public boolean areChangesMade() {
        return changesMade;
    }

    // Getter untuk parcelToEdit jika ParcelManagementController perlu mengambilnya setelah diubah
    public Parcel getEditedParcel() {
        return parcelToEdit;
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}