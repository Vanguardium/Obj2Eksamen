package no.usn.objekt2eksamen.frontend.pages;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class Tester implements SideBehandler {
    
    @Override
    public Parent getView() {
        BorderPane mainPane = new BorderPane();
        
        // Oppretter overskrift
        Label headerLabel = new Label("Tester Dashboard");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        // Lager hovedmeny
        VBox menuOptions = new VBox(10);
        Button registerNewCaseBtn = new Button("Registrer ny sak");
        Button submittedCasesBtn = new Button("Innsendte saker");
        Button searchBtn = new Button("Søk");
        
        menuOptions.getChildren().addAll(headerLabel, registerNewCaseBtn, submittedCasesBtn, searchBtn);
        menuOptions.setStyle("-fx-padding: 20px; -fx-alignment: center;");
        
        mainPane.setCenter(menuOptions);
        
        // Legger til handlinger for knappene
        registerNewCaseBtn.setOnAction(e -> navigateToRegisterNewCase());
        submittedCasesBtn.setOnAction(e -> navigateToSubmittedCases());
        searchBtn.setOnAction(e -> navigateToSearch());
        
        return mainPane;
    }
    
    private void navigateToRegisterNewCase() {
        System.out.println("Naviger til registrering av ny sak");
        // Logikk
    }
    
    private void navigateToSubmittedCases() {
        System.out.println("Naviger til innsendte saker");
        // Logikk
    }
    
    private void navigateToSearch() {
        System.out.println("Naviger til søk");
        // Logikk
    }
}