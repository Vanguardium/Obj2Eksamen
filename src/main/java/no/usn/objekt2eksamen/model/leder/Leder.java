package no.usn.objekt2eksamen.model.leder;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import no.usn.objekt2eksamen.model.SideBehandler;

public class Leder implements SideBehandler {
    
    @Override
    public Parent getView() {
        BorderPane mainPane = new BorderPane();
        
        // Oppretter overskrift
        Label headerLabel = new Label("Leder Dashboard");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        // Lager hovedmeny
        VBox menuOptions = new VBox(10);
        Button allCasesBtn = new Button("Alle saker");
        Button searchBtn = new Button("Søk");
        
        menuOptions.getChildren().addAll(headerLabel, allCasesBtn, searchBtn);
        menuOptions.setStyle("-fx-padding: 20px; -fx-alignment: center;");
        
        mainPane.setCenter(menuOptions);
        
        return mainPane;
    }
}