package no.usn.objekt2eksamen.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import no.usn.objekt2eksamen.kommunikasjon.ServerKlient;
import no.usn.objekt2eksamen.model.leder.Leder;
import no.usn.objekt2eksamen.model.tester.Tester;
import no.usn.objekt2eksamen.model.utvikler.Utvikler;
import no.usn.objekt2eksamen.server.modell.Bruker;

import java.io.*;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    @FXML
    private StackPane contentArea;
    
    @FXML
    private ComboBox<Bruker> userComboBox;
    
    private ServerKlient serverKlient;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (initializeServerConnection()) {
            loadUsers();
        } else {
            // Show error message in UI
            displayConnectionError();
        }
    }
    
    /**
     * Initialize connection to server
     * @return true if connection was successful, false otherwise
     */
    private boolean initializeServerConnection() {
        try {
            // Get instance of ServerKlient and connect to server
            serverKlient = ServerKlient.getInstance();
            serverKlient.connectToServer();
            return true;
        } catch (IOException e) {
            return false;
        }
    }
    
    private void displayConnectionError() {
        // Create a simple error message in the UI
        Label errorLabel = new Label("Unable to connect to server. Please check if the server is running.");
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(errorLabel);
    }
    
    /**
     * Load users from ServerKlient and populate ComboBox
     */
    private void loadUsers() {
        try {
            // Request users from server
            List<Bruker> brukere = serverKlient.hentBrukere();
            
            if (brukere != null && !brukere.isEmpty()) {
                // Convert to observable list and populate ComboBox
                ObservableList<Bruker> observableBrukere = FXCollections.observableArrayList(brukere);
                userComboBox.setItems(observableBrukere);
                
                // Configure display of users in ComboBox
                configureUserComboBox();
            }
        } catch (Exception e) {
            // Silent catch
        }
    }
    
    /**
     * Configure how users are displayed in the ComboBox
     */
    private void configureUserComboBox() {
        // Set cell factory to display username
        userComboBox.setCellFactory(param -> new ListCell<Bruker>() {
            @Override
            protected void updateItem(Bruker bruker, boolean empty) {
                super.updateItem(bruker, empty);
                setText(empty || bruker == null ? "" : bruker.getBrukernavn());
            }
        });
        
        // Configure the button cell (selected item display)
        userComboBox.setButtonCell(new ListCell<Bruker>() {
            @Override
            protected void updateItem(Bruker bruker, boolean empty) {
                super.updateItem(bruker, empty);
                setText(empty || bruker == null ? "" : bruker.getBrukernavn());
            }
        });
        
        userComboBox.setPromptText("Velg bruker");
    }
    
    @FXML
    private void handleUserSelection(ActionEvent event) {
        Bruker selectedBruker = userComboBox.getValue();
        if (selectedBruker != null) {
            boolean success = serverKlient.velgBruker(selectedBruker.getBrukernavn());
            
            if (success) {
                String rolle = selectedBruker.getRolle().toLowerCase();
                switch (rolle) {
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
            } else {
                System.err.println("Server rejected user selection");
            }
        }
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
    
    public void close() {
        if (serverKlient != null) {
            serverKlient.close();
        }
    }
}