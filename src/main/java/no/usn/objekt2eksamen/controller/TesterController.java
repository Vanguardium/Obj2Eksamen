package no.usn.objekt2eksamen.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.model.tester.TesterInnsendteSaker;
import no.usn.objekt2eksamen.model.tester.TesterRegistrerNySak;
import no.usn.objekt2eksamen.model.tester.TesterRegistrerNySak;
import no.usn.objekt2eksamen.model.tester.TesterSok;
import no.usn.objekt2eksamen.frontend.ApplicationContext;

import java.io.IOException;

public class TesterController {
    Klient klient;

    @FXML
    public void initialize() {
        this.klient = ApplicationContext.getInstance().getService(Klient.class);
    }

    @FXML
    private void handleBackButton(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/mainapplication-view.fxml"));
            Parent mainView = loader.load();
            
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            
            double currentWidth = stage.getScene().getWidth();
            double currentHeight = stage.getScene().getHeight();
            
            Scene scene = new Scene(mainView, currentWidth, currentHeight);
            
            stage.setScene(scene);
            stage.show();
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleViewCases(ActionEvent event) {
        try {
            TesterInnsendteSaker testerInnsendteSaker = new TesterInnsendteSaker();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            
            double currentWidth = stage.getScene().getWidth();
            double currentHeight = stage.getScene().getHeight();
            Scene scene = new Scene(testerInnsendteSaker.getView(), currentWidth, currentHeight);
            
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSearch(ActionEvent event) {
        try {
            TesterSok testerSok = new TesterSok(klient);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            
            double currentWidth = stage.getScene().getWidth();
            double currentHeight = stage.getScene().getHeight();
            Scene scene = new Scene(testerSok.getView(), currentWidth, currentHeight);
            
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleRegisterNewCase(ActionEvent event) {
        try {
            TesterRegistrerNySak registrerNySak = new TesterRegistrerNySak();
            
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            double currentWidth = stage.getScene().getWidth();
            double currentHeight = stage.getScene().getHeight();
        
            Scene scene = new Scene(registrerNySak.getView(), currentWidth, currentHeight);
        
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Error ved forsøk av å finne registrere sak view: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleUserSelection(ActionEvent event) {
        handleBackButton(event);
    }
}
