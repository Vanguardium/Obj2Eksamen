package no.usn.objekt2eksamen.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.model.TesterInnsendteSaker;

import java.io.IOException;

public class TesterController {

    @FXML
    private void handleBackButton(ActionEvent event) {
        try {
            // Load the main application view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/mainapplication-view.fxml"));
            Parent mainView = loader.load();
            
            // Get the current stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            
            // Set the main view in the current stage
            Scene scene = new Scene(mainView);
            stage.setScene(scene);
            stage.show();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleViewCases(ActionEvent event) {
        try {
            // Create the TesterInnsendteSaker model
            TesterInnsendteSaker testerInnsendteSaker = new TesterInnsendteSaker();
            
            // Get the current stage
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            
            // Set the innsendte saker view
            Scene scene = new Scene(testerInnsendteSaker.getView());
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSearch() {
        System.out.println("Search functionality not yet implemented");
    }
    
    @FXML
    private void handleRegisterNewCase() {
        System.out.println("Register new case functionality not yet implemented");
    }
    
    @FXML
    private void handleUserSelection(ActionEvent event) {
        // Call the existing back button handler
        handleBackButton(event);
    }
}
