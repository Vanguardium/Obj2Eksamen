package no.usn.objekt2eksamen.frontend.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.StackPane;
import no.usn.objekt2eksamen.frontend.model.*;
import javafx.scene.Node;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    @FXML
    private StackPane contentArea;
    
    @FXML
    private ComboBox<String> userComboBox;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize the ComboBox with user roles
        ObservableList<String> users = FXCollections.observableArrayList(
            "tester", "utvikler", "leder"
        );
        userComboBox.setItems(users);
    }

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
    
    public void loadView(Parent view) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
    }
    
    @FXML
    private void handleUserSelection(ActionEvent event) {
        String selectedUser = userComboBox.getValue();
        if (selectedUser != null) {
            switch (selectedUser) {
                case "leder":
                    goToLeder();
                    break;
                case "utvikler":
                    goToUtvikler();
                    break;
                case "tester":
                    goToTester();
                    break;
            }
        }
    }
    // Metoder for navigasjon
    // Hver metode laster inn en ny side basert på brukerens valg
    @FXML
    private void goToLeder() {
        Leder leder = new Leder();
        loadView(leder.getView());
    }
    
    @FXML
    private void goToUtvikler() {
        Utvikler utvikler = new Utvikler();
        loadView(utvikler.getView());
    }
    
    @FXML
    private void goToTester() {
        Tester tester = new Tester();
        loadView(tester.getView());
    }
}