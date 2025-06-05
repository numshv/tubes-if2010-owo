package com.labpro.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class PaginationController {

    @FXML
    private HBox paginationContainer;

    private int currentPage = 1;
    private int totalPages = 1;
    private Consumer<Integer> onPageChangeCallback;

    @FXML
    public void initialize() {
        paginationContainer.getStylesheets().add(
            getClass().getResource("/css/PaginationControl.css").toExternalForm()
        );
        updateView();
    }

    public void setOnPageChange(Consumer<Integer> callback) {
        this.onPageChangeCallback = callback;
    }

    public void updatePaging(int totalPages, int currentPage) {
        this.totalPages = totalPages > 0 ? totalPages : 1;
        this.currentPage = Math.max(1, Math.min(currentPage, this.totalPages));
        updateView();
    }

    private void updateView() {
        paginationContainer.getChildren().clear();

        Button prevButton = createNavButton("<");
        prevButton.setDisable(currentPage == 1);
        prevButton.setOnAction(e -> changePage(currentPage - 1));
        paginationContainer.getChildren().add(prevButton);

        paginationContainer.getChildren().addAll(createPageButtons());

        Button nextButton = createNavButton(">");
        nextButton.setDisable(currentPage == totalPages);
        nextButton.setOnAction(e -> changePage(currentPage + 1));
        paginationContainer.getChildren().add(nextButton);
    }
    
    private List<Node> createPageButtons() {
        List<Node> nodes = new ArrayList<>();
        
        if (totalPages <= 7) {
            for (int i = 1; i <= totalPages; i++) {
                nodes.add(createPageButton(i));
            }
            return nodes;
        }

        nodes.add(createPageButton(1));

        if (currentPage > 4) {
            nodes.add(createEllipsis());
        }

        int start = Math.max(2, currentPage - 1);
        int end = Math.min(totalPages - 1, currentPage + 1);

        if (currentPage <= 3) {
            start = 2;
            end = 4;
        }

        if (currentPage >= totalPages - 2) {
            start = totalPages - 3;
            end = totalPages - 1;
        }
        
        for (int i = start; i <= end; i++) {
            nodes.add(createPageButton(i));
        }

        if (currentPage < totalPages - 3) {
            nodes.add(createEllipsis());
        }

        nodes.add(createPageButton(totalPages));

        return nodes;
    }

    private Button createPageButton(int page) {
        Button button = new Button(String.valueOf(page));
        button.getStyleClass().add("pagination-button");
        if (page == currentPage) {
            button.getStyleClass().add("current-page");
        }
        button.setOnAction(e -> changePage(page));
        return button;
    }
    
    private Label createEllipsis() {
        Label ellipsis = new Label("...");
        ellipsis.getStyleClass().add("ellipsis-label");
        return ellipsis;
    }

    private Button createNavButton(String text) {
        Button button = new Button(text);
        button.getStyleClass().add("navigation-button");
        return button;
    }

    private void changePage(int newPage) {
        if (newPage >= 1 && newPage <= totalPages) {
            currentPage = newPage;
            updateView(); // Perbarui tampilan setelah mengubah halaman
            if (onPageChangeCallback != null) {
                onPageChangeCallback.accept(currentPage);
            }
        }
    }

    public int getCurrentPage() {
        return this.currentPage;
    }
}