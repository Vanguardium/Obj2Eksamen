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
import no.usn.objekt2eksamen.frontend.socket.Klient; // Using Klient instead of ServerKlient
import no.usn.objekt2eksamen.server.kommunikasjon.KommandoMelding;
import no.usn.objekt2eksamen.model.leder.Leder;
import no.usn.objekt2eksamen.model.tester.Tester;
import no.usn.objekt2eksamen.model.utvikler.Utvikler;
import no.usn.objekt2eksamen.server.modell.Bruker;

import java.io.*;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    @FXML
    private StackPane contentArea;
    
    @FXML
    private ComboBox<Bruker> userComboBox;
    
    private Klient klient; // Using Klient instance
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (initializeServerConnection()) {
            loadUsers();
        } else {
            displayConnectionError();
        }
    }
    
    /**
     * Initialize connection to server using Klient
     * @return true if connection was successful, false otherwise
     */
    private boolean initializeServerConnection() {
        try {
            klient = new Klient(); // Create new Klient instance
            return klient.kobleOpp(); // Connect to server
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private void displayConnectionError() {
        Label errorLabel = new Label("Kunne ikke koble til serveren. Sjekk at serveren kjører.");
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(errorLabel);
    }
    
    /**
     * Load users from database through Klient
     */
    private void loadUsers() {
        try {
            // Using Klient's convenient hentBruker() method
            List<Bruker> brukere = klient.hentBruker();
            
            if (brukere != null && !brukere.isEmpty()) {
                // Convert to observable list and populate ComboBox
                ObservableList<Bruker> observableBrukere = 
                    FXCollections.observableArrayList(brukere);
                userComboBox.setItems(observableBrukere);
                
                // Configure display of users in ComboBox
                configureUserComboBox();
            } else {
                // Alternative: use sendKommando directly
                KommandoMelding svar = klient.sendKommando(
                    KommandoMelding.Kommando.HENT_BRUKERE, 
                    null
                );
                
                if (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
                    @SuppressWarnings("unchecked")
                    List<Bruker> mottatteBrukere = (List<Bruker>) svar.getPayload();
                    
                    if (mottatteBrukere != null && !mottatteBrukere.isEmpty()) {
                        ObservableList<Bruker> observableBrukere = 
                            FXCollections.observableArrayList(mottatteBrukere);
                        userComboBox.setItems(observableBrukere);
                        configureUserComboBox();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Feil ved henting av brukere: " + e.getMessage());
        }
    }
    
    private void configureUserComboBox() {
        // Set cell factory to display username
        userComboBox.setCellFactory(param -> new ListCell<Bruker>() {
            @Override
            protected void updateItem(Bruker bruker, boolean empty) {
                super.updateItem(bruker, empty);
                setText(empty || bruker == null ? "" : bruker.getBrukernavn());
            }
        });
        
        // Configure the button cell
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
            // FIXED: Changed from HENT_BRUKERE to VELG_BRUKER
            KommandoMelding svar = klient.sendKommando(
                KommandoMelding.Kommando.VELG_BRUKER, // Fixed command
                selectedBruker.getBrukernavn()
            );
            
            boolean success = (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS);
            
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
                System.err.println("Serveren avviste brukervalget");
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
        if (klient != null) {
            klient.kobleNed(); // Using kobleNed() from Klient
        }
    }
}