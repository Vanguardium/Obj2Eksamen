package no.usn.objekt2eksamen.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import no.usn.objekt2eksamen.common.modell.Bruker;
import no.usn.objekt2eksamen.frontend.ApplicationContext;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.model.leder.Leder;
import no.usn.objekt2eksamen.model.tester.Tester;
import no.usn.objekt2eksamen.model.utvikler.Utvikler;

import java.io.IOException;
import java.util.List;

public class MainController {
    @FXML
    private StackPane contentArea;
    
    @FXML
    private ComboBox<Bruker> userComboBox;
    
    private Klient klient;
    
    @FXML
    public void initialize() {
        this.klient = ApplicationContext.getInstance().getService(Klient.class);
        if (klient != null) {
            if (klient.erÅpen()) {
                loadUsersIntoComboBox();
            } else {
                tryConnectToServer();
            }
        } else {
            displayError("Klient service ikke tilgjengelig");
        }
    }
    
    private void tryConnectToServer() {
        try {
            // Attempt to connect or reconnect
             if (klient.kobleOpp() && klient.erÅpen()) {
                loadUsersIntoComboBox();
            } else {
                displayConnectionError();
            }
        } catch (Exception e) {
            displayError("Kunne ikke koble til server: " + e.getMessage());
        }
    }


    private void loadUsersIntoComboBox() {
        try {
            List<Bruker> users = klient.hentBruker();
            if (users != null && !users.isEmpty()) {
                userComboBox.setItems(FXCollections.observableArrayList(users));
                userComboBox.setPromptText("Velg bruker");
            } else {
                displayError("Ingen brukere funnet i systemet");
            }
        } catch (Exception e) {
            e.printStackTrace();
            displayError("Feil ved henting av brukere: " + e.getMessage());
        }
    }
    
    private void displayConnectionError() {
        Label errorLabel = new Label("Kunne ikke koble til serveren. Sjekk at serveren kjører.");
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
        contentArea.getChildren().clear();
        contentArea.getChildren().add(errorLabel);
    }
    
    private void displayError(String message) {
        Label errorLabel = new Label(message);
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
        contentArea.getChildren().add(errorLabel);
    }
    
    /**
     * Handle user selection from ComboBox
     */
    @FXML
    private void handleUserSelection(ActionEvent event) {
        Bruker selectedUser = userComboBox.getValue();
        if (selectedUser == null) {
            return;
        }
        
        String role = selectedUser.getRolle().toUpperCase();
        
        switch (role) {
            case "LEDER":
                Leder leder = new Leder();
                if (leder instanceof KlientAware) {
                    ((KlientAware) leder).setKlient(klient);
                }
                loadView(leder.getView());
                break;
            case "UTVIKLER":
                Utvikler utvikler = new Utvikler();
                if (utvikler instanceof KlientAware) {
                    ((KlientAware) utvikler).setKlient(klient);
                }
                loadView(utvikler.getView());
                break;
            case "TESTER":
                Tester tester = new Tester();
                if (tester instanceof KlientAware) {
                    ((KlientAware) tester).setKlient(klient);
                }
                loadView(tester.getView());
                break;
            default:
                displayError("Ukjent rolle: " + role);
        }
    }
    
    /**
     * Load a view directly
     */
    public void loadView(Parent view) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
    }
    
    /**
     * Load a page by FXML path
     */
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
    
    public void close() {
        // No need to do anything here since MainApplication handles cleanup
    }
}
interface KlientAware {
    void setKlient(Klient klient);
}
