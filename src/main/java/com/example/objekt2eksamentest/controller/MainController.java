package com.example.objekt2eksamentest.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import java.io.IOException;

public class MainController {
    @FXML
    private StackPane contentArea;

    public void loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node page = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void goToLeder() {
        loadPage("/com/example/objekt2eksamentest/leder-view.fxml");
    }
    
    @FXML
    private void goToUtvikler() {
        loadPage("/com/example/objekt2eksamentest/utvikler-view.fxml");
    }
    
    @FXML
    private void goToTester() {
        loadPage("/com/example/objekt2eksamentest/tester-view.fxml");
    }
}