package no.usn.objekt2eksamen.model.tester;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.common.modell.Sak;
import no.usn.objekt2eksamen.controller.TesterInnsendteSakerController;
import no.usn.objekt2eksamen.model.SideBehandler;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.common.kommunikasjon.KommandoMelding;
import no.usn.objekt2eksamen.frontend.ApplicationContext;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

public class TesterInnsendteSaker implements SideBehandler {
    private Parent view;
    private List<Sak> saker = new ArrayList<>();
    private List<Sak> alleSaker = new ArrayList<>(); // Store all unfiltered cases for reference
    private Klient klient;
    private TesterInnsendteSakerController controller;

    public TesterInnsendteSaker() {
        // Get client reference first
        this.klient = ApplicationContext.getInstance().getService(Klient.class);
        
        if (this.klient == null) {
            System.err.println("ERROR: Klient service is not available");
        } else {
            System.out.println("Klient service acquired successfully");
        }
        
        // Initialize the view
        initializeView();
        
        // Then load data in background
        CompletableFuture.runAsync(this::loadSaker);
    }

    private void handleConnectionError(String message) {
        System.err.println(message);
        // Don't try to call controller.showError anymore
    }
    
    private void loadSaker() {
        if (klient == null) {
            System.err.println("Cannot load cases: Klient is null");
            handleConnectionError("Klient service unavailable");
            return;
        }
        
        if (!klient.erÅpen()) {
            System.err.println("Connection is closed, attempting to reconnect...");
            try {
                if (!klient.kobleOpp()) {
                    handleConnectionError("Could not reconnect to server");
                    return;
                }
            } catch (Exception e) {
                handleConnectionError("Reconnection failed: " + e.getMessage());
                return;
            }
        }
        
        try {
            System.out.println("Sending HENT_ALLE_SAKER command...");
            
            KommandoMelding svar = klient.sendKommando(
                KommandoMelding.Kommando.HENT_ALLE_SAKER, null);
            
            System.out.println("Received response: " + (svar != null ? svar.getKommando() : "null"));
            
            if (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
                Object payload = svar.getPayload();
                System.out.println("Payload type: " + (payload != null ? payload.getClass().getName() : "null"));
                
                if (payload instanceof List<?>) {
                    List<?> receivedList = (List<?>) payload;
                    
                    if (!receivedList.isEmpty()) {
                        System.out.println("First item type: " + receivedList.get(0).getClass().getName());
                    }
                    
                    final List<Sak> mottatteSaker = new ArrayList<>();
                    for (Object item : receivedList) {
                        if (item instanceof Sak) {
                            mottatteSaker.add((Sak) item);
                        } else {
                            System.err.println("Warning: Received non-Sak item: " + 
                                (item != null ? item.getClass().getName() : "null"));
                        }
                    }
                    
                    // Store all cases for possible future use
                    alleSaker.clear();
                    alleSaker.addAll(mottatteSaker);
                    
                    // Filter to only show status 1 cases
                    final List<Sak> filteredSaker = mottatteSaker.stream()
                        .filter(sak -> sak.getStatus() != null && sak.getStatus().getStatusId() == 1)
                        .collect(Collectors.toList());
                    
                    Platform.runLater(() -> {
                        saker.clear();
                        saker.addAll(filteredSaker); // Use filtered list instead of all cases
                        
                        if (controller != null) {
                            System.out.println("Updating controller with " + filteredSaker.size() + 
                                " cases (status 1 only, filtered from " + mottatteSaker.size() + " total cases)");
                            controller.setSaker(saker);
                        } else {
                            System.err.println("Controller is null, cannot update view");
                        }
                    });
                    
                    System.out.println("Loaded " + filteredSaker.size() + 
                        " cases with status 1 (out of " + mottatteSaker.size() + " total cases)");
                } else {
                    handleConnectionError("Unexpected payload type: " + 
                        (payload != null ? payload.getClass().getName() : "null"));
                }
            } else {
                handleConnectionError("Error loading cases: " + 
                    (svar != null ? svar.getPayload() : "No response from server"));
            }
        } catch (Exception e) {
            e.printStackTrace();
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
        return saker; // This will only contain cases with status 1
    }
    
    public List<Sak> getAllSaker() {
        return alleSaker;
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
