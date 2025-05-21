package no.usn.objekt2eksamen.model.tester;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.controller.TesterInnsendteSakerController;
import no.usn.objekt2eksamen.model.SideBehandler;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.server.kommunikasjon.KommandoMelding;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TesterInnsendteSaker implements SideBehandler {
    private Parent view;
    private List<Sak> saker = new ArrayList<>();
    private Klient klient;
    private TesterInnsendteSakerController controller;
    
    public TesterInnsendteSaker() {
        // First initialize the view with loading indicator
        initializeView();
        // Then connect and load data in background
        CompletableFuture.runAsync(this::initializeServerConnection)
            .thenRun(this::loadSaker);
    }
    
    private void initializeServerConnection() {
        klient = new Klient();
        if (!klient.kobleOpp()) {
            handleConnectionError("Could not connect to server");
        }
    }
    
    private void handleConnectionError(String message) {
        System.err.println(message);
        // Don't try to call controller.showError anymore
    }
    
    private void loadSaker() {
        if (klient == null) return;
        
        try {
            KommandoMelding svar = klient.sendKommando(
                KommandoMelding.Kommando.HENT_SAKER, null);
            
            if (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
                @SuppressWarnings("unchecked")
                List<Sak> mottatteSaker = (List<Sak>) svar.getPayload();
                
                Platform.runLater(() -> {
                    if (mottatteSaker != null) {
                        saker.clear();
                        saker.addAll(mottatteSaker);
                    }
                    
                    if (controller != null) {
                        controller.updateTableData(); // Use this instead of updateView()
                    }
                });
                
                System.out.println("Loaded " + (mottatteSaker != null ? mottatteSaker.size() : 0) + " cases");
            } else {
                handleConnectionError("Error loading cases: " + 
                    (svar != null ? svar.getPayload() : "No response from server"));
            }
        } catch (Exception e) {
            handleConnectionError("Failed to load cases: " + e.getMessage());
        }
    }
    
    private void initializeView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/no/usn/objekt2eksamen/frontend/view/testerinnsendtesaker-view.fxml"));
            view = loader.load();
            
            controller = loader.getController();
            controller.setModel(this);
            
        } catch (IOException e) {
            e.printStackTrace();
            BorderPane fallbackView = new BorderPane();
            Label errorLabel = new Label("Error loading view: " + e.getMessage());
            fallbackView.setCenter(errorLabel);
            view = fallbackView;
        }
    }
    
    public List<Sak> getSaker() {
        return saker;
    }
    
    @Override
    public Parent getView() {
        return view;
    }
    
    public void refreshSaker() {
        CompletableFuture.runAsync(this::loadSaker);
    }
    
    public void close() {
        if (klient != null) {
            try {
                klient.kobleNed();
            } catch (Exception e) {
                System.err.println("Error closing connection: " + e.getMessage());
            } finally {
                klient = null;
            }
        }
    }
}
