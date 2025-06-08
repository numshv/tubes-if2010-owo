package com.labpro.controller;

import java.net.URL;
import java.util.ResourceBundle;

import com.labpro.datastore.DataStore;
import com.labpro.model.entity.Shipment;
import com.labpro.repository.ShipmentRepository;
import com.labpro.repository.ShipmentSearcher;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

public class SearchbarController implements Initializable {

    @FXML
    private TextField searchField;

    @FXML
    private ImageView searchIcon;

    @FXML
    private StackPane searchbarContainer;

    private ShipmentSearcher<Shipment> shipmentSearcher;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize the searchbar
        setupSearchField();
        setupSearchIcon();

        ShipmentRepository repository = (ShipmentRepository) DataStore.getInstance().getRepository(Shipment.class);
        this.shipmentSearcher = new ShipmentSearcher<>(repository);

        // Ensure the TextField starts unfocused to show placeholder
        searchField.setFocusTraversable(false);

        // Set focus traversable back to true after a short delay
        javafx.application.Platform.runLater(() -> {
            searchField.setFocusTraversable(true);
        });


        searchField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                searchbarContainer.getStyleClass().remove("unfocused");
                if (!searchbarContainer.getStyleClass().contains("focused")) {
                    searchbarContainer.getStyleClass().add("focused");
                }
            } else {
                searchbarContainer.getStyleClass().remove("focused");
                if (!searchbarContainer.getStyleClass().contains("unfocused")) {
                    searchbarContainer.getStyleClass().add("unfocused");
                }
            }
        });
    }

    private void setupSearchField() {
        // Add event handlers for search field
        searchField.setOnKeyReleased(this::handleKeyReleased);

        // Focus and blur events for styling
        searchField.focusedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                // Field is focused
                onSearchFieldFocused();
            } else {
                // Field lost focus
                onSearchFieldBlurred();
            }
        });
    }

    private void setupSearchIcon() {
        // Make search icon clickable
        searchIcon.setOnMouseClicked(this::handleSearchIconClick);

        // Add hover effects
        searchIcon.setOnMouseEntered(e -> searchIcon.setOpacity(0.8));
        searchIcon.setOnMouseExited(e -> searchIcon.setOpacity(0.6));
    }

    @FXML
    private void handleKeyReleased(KeyEvent event) {
        String searchText = searchField.getText();

        // Handle Enter key for search
        if (event.getCode().toString().equals("ENTER")) {
            performSearch(searchText);
        } else {
            // Real-time search as user types (optional)
            onSearchTextChanged(searchText);
        }
    }

    @FXML
    private void handleSearchIconClick(MouseEvent event) {
        String searchText = searchField.getText();
        performSearch(searchText);
    }

    private void onSearchFieldFocused() {
        searchbarContainer.getStyleClass().remove("unfocused");
        if (!searchbarContainer.getStyleClass().contains("focused")) {
            searchbarContainer.getStyleClass().add("focused");
        }
    }

    private void onSearchFieldBlurred() {
        searchbarContainer.getStyleClass().remove("focused");
        if (!searchbarContainer.getStyleClass().contains("unfocused")) {
            searchbarContainer.getStyleClass().add("unfocused");
        }
    }


    private void onSearchTextChanged(String searchText) {
        // Handle real-time search (optional)
        System.out.println("Search text changed: " + searchText);

        // You can implement real-time filtering here
        // For example, filter a list or table based on the search text
    }

    private void performSearch(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            System.out.println("Empty search query. Consider clearing results or showing all items.");
            return;
        }

    }

    // Public methods for external access
    public String getSearchText() {
        return searchField.getText();
    }

    public void setSearchText(String text) {
        searchField.setText(text);
    }

    public void clearSearch() {
        searchField.clear();
    }

    public void focusSearchField() {
        searchField.requestFocus();
    }
}