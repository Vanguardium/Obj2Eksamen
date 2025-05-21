package no.usn.objekt2eksamen.model.tester;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.controller.TesterInnsendteSakerController;
import no.usn.objekt2eksamen.model.SideBehandler;
import no.usn.objekt2eksamen.kommunikasjon.ServerKlient;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class TesterInnsendteSaker implements SideBehandler {
    private Parent view;
    private List<Sak> saker;
    private ServerKlient serverKlient;
    
    public TesterInnsendteSaker() {
        initializeServerConnection();
        loadSaker();
        initializeView();
    }
    
    // Connect to server using the ServerKlient singleton
    private void initializeServerConnection() {
        try {
            serverKlient = ServerKlient.getInstance();
            if (!serverKlient.isConnected()) {
                serverKlient.connectToServer();
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Kunne ikke koble til serveren: " + e.getMessage());
        }
    }
    
    // Laster databasen fra serveren
    private void loadSaker() {
        saker = new ArrayList<>();
        if (serverKlient != null && serverKlient.isConnected()) {
            try {
                saker = serverKlient.hentSaker();
                System.out.println("Funnet " + (saker != null ? saker.size() : 0) + " saker fra databasen");
                if (saker == null) {
                    saker = new ArrayList<>();
                }
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("Henting av saker feilet: " + e.getMessage());
            }
        } else {
            System.out.println("Henting av saker feilet fra ServerKlient" + 
                              (serverKlient == null ? "null" : "Ikke tilkoblet"));
        }
    }
    
    private void initializeView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/testerinnsendtesaker-view.fxml"));
            view = loader.load();
            
            // Sender saker til controller
            TesterInnsendteSakerController controller = loader.getController();
            controller.setModel(this);
            
        } catch (IOException e) {
            e.printStackTrace();
            BorderPane fallbackView = new BorderPane();
            Label errorLabel = new Label("Feil ved lasting av innsendte saker: " + e.getMessage());
            fallbackView.setCenter(errorLabel);
            view = fallbackView;
        }
    }
    
    // Tilgang til data, kan brukes av controller
    public List<Sak> getSaker() {
        return saker;
    }
    
    @Override
    public Parent getView() {
        return view;
    }
    
    // 
    public void close() {
    }
    
    // Metode for å oppdatere saker
    public void refreshSaker() {
        loadSaker();
    }
}
