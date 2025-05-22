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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/tester-view.fxml"));
            
            view = loader.load();
            
        } catch (IOException e) {
            e.printStackTrace();
            BorderPane fallbackView = new BorderPane();
            Label errorLabel = new Label("Error ved lasting av view: " + e.getMessage());
            fallbackView.setCenter(errorLabel);
            view = fallbackView;
        }
    }
    
    @Override
    public Parent getView() {
        return view;
    }
}