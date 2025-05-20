package no.usn.objekt2eksamen.model.utvikler;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import no.usn.objekt2eksamen.model.SideBehandler;

public class Utvikler implements SideBehandler {
    
    @Override
    public Parent getView() {
        BorderPane mainPane = new BorderPane();
        
        // Lager overskrift
        Label headerLabel = new Label("Utvikler Dashboard");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        // Oppretter hovedmeny
        VBox menuOptions = new VBox(10);
        Button assignedCasesBtn = new Button("Mine tildelte saker");
        Button searchBtn = new Button("Søk");
        
        menuOptions.getChildren().addAll(headerLabel, assignedCasesBtn, searchBtn);
        menuOptions.setStyle("-fx-padding: 20px; -fx-alignment: center;");
        
        mainPane.setCenter(menuOptions);
        
        return mainPane;
    }
}