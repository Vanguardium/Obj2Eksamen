package no.usn.objekt2eksamen.model.tester;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.model.SideBehandler;

import java.io.IOException;

public class Tester implements SideBehandler {
    private Parent view;
    
    public Tester() {
        try {
            // Load the FXML file
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/tester-view.fxml"));
            
            // Load the view
            view = loader.load();
            
        } catch (IOException e) {
            e.printStackTrace();
            // Provide a fallback view if loading fails
            BorderPane fallbackView = new BorderPane();
            Label errorLabel = new Label("Error loading tester view: " + e.getMessage());
            fallbackView.setCenter(errorLabel);
            view = fallbackView;
        }
    }
    
    @Override
    public Parent getView() {
        return view;
    }
}