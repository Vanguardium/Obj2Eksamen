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
    private List<Sak> alleSaker = new ArrayList<>();
    private Klient klient;
    private TesterInnsendteSakerController controller;

    public TesterInnsendteSaker() {
        this.klient = ApplicationContext.getInstance().getService(Klient.class);
        
        if (this.klient == null) {
            System.err.println("ERROR: Klient service er ikke tilgjengelig");
        } else {
            System.out.println("Klient service hentet");
        }
        
        initializeView();
        
        CompletableFuture.runAsync(this::loadSaker);
    }

    private void handleConnectionError(String message) {
        System.err.println(message);
    }
    
    private void loadSaker() {
        if (klient == null) {
            System.err.println("Kan ikke laste saker: Klient is null");
            handleConnectionError("Klient service utilgjengelig");
            return;
        }
        
        if (!klient.erÅpen()) {
            System.err.println("Tilkobling avbrutt, prøver å koble opp igjen");
            try {
                if (!klient.kobleOpp()) {
                    handleConnectionError("Kunne ikke koble til server");
                    return;
                }
            } catch (Exception e) {
                handleConnectionError("Gjenoppkobling feilet: " + e.getMessage());
                return;
            }
        }
        
        try {
            System.out.println("Sender HENT_ALLE_SAKER kommando...");
            
            KommandoMelding svar = klient.sendKommando(
                KommandoMelding.Kommando.HENT_ALLE_SAKER, null);
            
            System.out.println("Motatt respons: " + (svar != null ? svar.getKommando() : "null"));
            
            if (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
                Object payload = svar.getPayload();
                System.out.println("Payload type: " + (payload != null ? payload.getClass().getName() : "null"));
                
                if (payload instanceof List<?>) {
                    List<?> receivedList = (List<?>) payload;
                    
                    if (!receivedList.isEmpty()) {
                        System.out.println("Første item type: " + receivedList.get(0).getClass().getName());
                    }
                    
                    final List<Sak> mottatteSaker = new ArrayList<>();
                    for (Object item : receivedList) {
                        if (item instanceof Sak) {
                            mottatteSaker.add((Sak) item);
                        } else {
                            System.err.println("Mottokk ikke sak " + 
                                (item != null ? item.getClass().getName() : "null"));
                        }
                    }
                    
                    alleSaker.clear();
                    alleSaker.addAll(mottatteSaker);
                    
                    final List<Sak> filteredSaker = mottatteSaker.stream()
                        .filter(sak -> sak.getStatus() != null && sak.getStatus().getStatusId() == 1)
                        .collect(Collectors.toList());
                    
                    Platform.runLater(() -> {
                        saker.clear();
                        saker.addAll(filteredSaker);
                        
                        if (controller != null) {
                            System.out.println("Oppdaterer controller med " + filteredSaker.size() + 
                                " Saker med status 1 (Av " + mottatteSaker.size() + " saker totalt)");
                            controller.setSaker(saker);
                        } else {
                            System.err.println("Controller er null, kan ikke oppdatere view");
                        }
                    });
                    
                    System.out.println("Lastet " + filteredSaker.size() + 
                        " Saker med status 1 (Av " + mottatteSaker.size() + " saker totalt)");
                } else {
                    handleConnectionError("Uforutsett payload: " + 
                        (payload != null ? payload.getClass().getName() : "null"));
                }
            } else {
                handleConnectionError("Error ved lasting av saker: " + 
                    (svar != null ? svar.getPayload() : "Ingen respons fra server"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            handleConnectionError("Feil ved lasting av saker: " + e.getMessage());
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
            Label errorLabel = new Label("Error ved lasting av view: " + e.getMessage());
            fallbackView.setCenter(errorLabel);
            view = fallbackView;
        }
    }
    
    public List<Sak> getSaker() {
        return saker;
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
                System.err.println("Error kobling feilet " + e.getMessage());
            } finally {
                klient = null;
            }
        }
    }
}
