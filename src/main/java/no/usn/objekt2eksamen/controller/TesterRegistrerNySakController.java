package no.usn.objekt2eksamen.controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.common.modell.Sak;
import no.usn.objekt2eksamen.model.tester.TesterRegistrerNySak;
import no.usn.objekt2eksamen.frontend.ApplicationContext;
import no.usn.objekt2eksamen.frontend.socket.Klient;

import java.io.IOException;

public class TesterRegistrerNySakController {
    @FXML
    private TextField tittelField;
    
    @FXML
    private TextArea beskrivelseArea;
    
    @FXML
    private ComboBox<Sak.Prioritet> prioritetComboBox;
    
    @FXML
    private Label statusLabel;
    
    @FXML
    private Button submitButton;
    
    @FXML
    private Button tilbakeButton;
    
    private TesterRegistrerNySak model;
    
    @FXML
    public void initialize() {
        // Initialize the priority combobox
        prioritetComboBox.setItems(FXCollections.observableArrayList(Sak.Prioritet.values()));
        
        // Set default priority
        prioritetComboBox.setValue(Sak.Prioritet.MIDDELS);
        
        // Set prompt texts
        tittelField.setPromptText("Skriv inn tittel på saken");
        beskrivelseArea.setPromptText("Beskriv saken her...");
        
        // Status label initially empty
        statusLabel.setText("");
    }
    
    public void setModel(TesterRegistrerNySak model) {
        this.model = model;
    }
    
    @FXML
    private void handleSubmit(ActionEvent event) {
        // Clear any previous status
        statusLabel.setText("");
        statusLabel.setTextFill(Color.BLACK);
        
        // Validate form
        if (!validateForm()) {
            return;
        }
        
        // Form is valid, submit
        String tittel = tittelField.getText().trim();
        String beskrivelse = beskrivelseArea.getText().trim();
        Sak.Prioritet prioritet = prioritetComboBox.getValue();
        
        // Try to register the case using the simplified method
        // It will use default values for the other attributes
        boolean success = model.registrerSak(tittel, beskrivelse, prioritet);
        
        if (success) {
            visSuccess("Saken ble registrert!");
            clearForm();
        }
    }
    
    @FXML
    private void handleTilbake(ActionEvent event) {
        try {
            // Load the tester view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/tester-view.fxml"));
            Parent testerView = loader.load();
            
            // Get the stage and set the scene
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(testerView);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            visError("Kunne ikke gå tilbake: " + e.getMessage());
        }
    }
    
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        
        // Check title
        if (tittelField.getText().trim().isEmpty()) {
            errors.append("Tittel må fylles ut\n");
        }
        
        // Check description
        if (beskrivelseArea.getText().trim().isEmpty()) {
            errors.append("Beskrivelse må fylles ut\n");
        }
        
        // Check priority
        if (prioritetComboBox.getValue() == null) {
            errors.append("Prioritet må velges\n");
        }
        
        // If there are errors, show them and return false
        if (errors.length() > 0) {
            visError(errors.toString());
            return false;
        }
        
        return true;
    }
    
    public void visError(String message) {
        statusLabel.setText(message);
        statusLabel.setTextFill(Color.RED);
    }
    
    public void visSuccess(String message) {
        statusLabel.setText(message);
        statusLabel.setTextFill(Color.GREEN);
    }
    
    private void clearForm() {
        tittelField.clear();
        beskrivelseArea.clear();
        prioritetComboBox.setValue(Sak.Prioritet.MIDDELS);
    }
}