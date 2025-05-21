package no.usn.objekt2eksamen.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;
import no.usn.objekt2eksamen.frontend.MainApplication;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.model.leder.Leder;
import no.usn.objekt2eksamen.model.tester.Tester;
import no.usn.objekt2eksamen.model.utvikler.Utvikler;

import java.io.*;
import java.net.URL;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    @FXML
    private StackPane contentArea;
    
    @FXML
    private HBox navigationButtonsBox;
    
    private Klient klient; // Using Klient instance
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (initializeServerConnection()) {
            setupNavigationButtons();
        } else {
            displayConnectionError();
        }
    }
    
    /**
     * Initialize connection to server using Klient from MainApplication
     * @return true if connection was successful, false otherwise
     */
    private boolean initializeServerConnection() {
        try {
            // Use the shared client instance from MainApplication
            klient = MainApplication.getKlient();
            
            if (klient == null) {
                System.err.println("Failed to get Klient instance from MainApplication");
                return false;
            }
            
            return true;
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
     * Set up role navigation buttons
     */
    private void setupNavigationButtons() {
        // Create role navigation buttons if they don't exist in FXML
        if (navigationButtonsBox == null) {
            navigationButtonsBox = new HBox(10); // 10px spacing
            
            // Add to the top of the contentArea or somewhere appropriate
            contentArea.getChildren().add(0, navigationButtonsBox);
        }
        
        // Clear existing buttons
        navigationButtonsBox.getChildren().clear();
        
        // Create role buttons
        Button lederButton = createRoleButton("Leder", event -> goToLeder(event));
        Button utviklerButton = createRoleButton("Utvikler", event -> goToUtvikler(event));
        Button testerButton = createRoleButton("Tester", event -> goToTester(event));
        
        // Add buttons to the container
        navigationButtonsBox.getChildren().addAll(lederButton, utviklerButton, testerButton);
    }
    
    /**
     * Create a styled role button
     */
    private Button createRoleButton(String text, javafx.event.EventHandler<ActionEvent> handler) {
        Button button = new Button(text);
        button.setOnAction(handler);
        button.setPrefWidth(120);
        button.setStyle("-fx-font-size: 14px;");
        return button;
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
    
    /**
     * Load a view directly
     */
    public void loadView(Parent view) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
    }
    
    /**
     * Navigate to Leder view
     */
    @FXML
    private void goToLeder(ActionEvent event) {
        Leder leder = new Leder();
        // Pass Klient to Leder if needed
        if (leder instanceof KlientAware) {
            ((KlientAware) leder).setKlient(klient);
        }
        loadView(leder.getView());
    }
    
    /**
     * Navigate to Utvikler view
     */
    @FXML
    private void goToUtvikler(ActionEvent event) {
        Utvikler utvikler = new Utvikler();
        // Pass Klient to Utvikler if needed
        if (utvikler instanceof KlientAware) {
            ((KlientAware) utvikler).setKlient(klient);
        }
        loadView(utvikler.getView());
    }
    
    /**
     * Navigate to Tester view
     */
    @FXML
    private void goToTester(ActionEvent event) {
        Tester tester = new Tester();
        // Pass Klient to Tester if needed
        if (tester instanceof KlientAware) {
            ((KlientAware) tester).setKlient(klient);
        }
        loadView(tester.getView());
    }
    
    /**
     * Handle user selection from ComboBox
     * This method exists to maintain compatibility with the FXML
     */
    @FXML
    private void handleUserSelection(ActionEvent event) {
        // This method is referenced in the FXML but no longer used in our direct navigation approach
        System.out.println("Note: handleUserSelection was called but does nothing in the current implementation");
        
        // If you want to restore functionality later, you can add code here
        // For now, we're using direct role navigation buttons
    }
    
    public void close() {
        // No need to do anything here since MainApplication handles cleanup
    }
}

/**
 * Interface for components that need Klient access
 */
interface KlientAware {
    void setKlient(Klient klient);
}