package no.usn.objekt2eksamen.model.tester;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.*;
import javafx.stage.*;
import no.usn.objekt2eksamen.common.kommunikasjon.KommandoMelding;
import no.usn.objekt2eksamen.common.modell.Sak;
import no.usn.objekt2eksamen.common.modell.Sak.Prioritet;
import no.usn.objekt2eksamen.controller.TesterRegistrerNySakController;
import no.usn.objekt2eksamen.frontend.ApplicationContext;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.model.SideBehandler;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;



public class TesterRegistrerNySak implements SideBehandler {
    private Parent view;
    private Klient klient;
    private TesterRegistrerNySakController controller;
    private String brukernavn = "tester";

    public TesterRegistrerNySak() {
        // Get client reference
        this.klient = ApplicationContext.getInstance().getService(Klient.class);
        
        if (this.klient == null) {
            System.err.println("ERROR: Klient service is not available");
        } else {
            System.out.println("Klient service acquired successfully");
        }
        
        // Initialize the view
        initializeView();
    }
    
    private void initializeView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/no/usn/objekt2eksamen/frontend/view/testerregistrernysak-view.fxml"));
            view = loader.load();
            
            controller = loader.getController();
            controller.setModel(this);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load view: " + e.getMessage());
        }
    }
    
    @Override
    public Parent getView() {
        return view;
    }
    
    /**
     * Registers a new case with all available attributes
     */
    public boolean registrerSak(String tittel, String beskrivelse, Sak.Prioritet prioritet,
                           int kategoriId, int statusId, String reporter, String mottaker,
                           String utviklerkommentar, String testerTilbakemelding) {
        if (klient == null || !klient.erÅpen()) {
            System.err.println("Cannot register case: Client is null or connection is closed");
            controller.visError("Kunne ikke koble til server. Vennligst prøv igjen senere.");
            return false;
        }
        
        try {
            // Create new case with all attributes
            Sak nySak = new Sak();
            nySak.setTittel(tittel);
            nySak.setBeskrivelse(beskrivelse);
            nySak.setPrioritet(prioritet);
            nySak.setKategoriId(kategoriId);
            nySak.setStatusId(statusId);
            nySak.setReporter(reporter);
            nySak.setMotaker(mottaker);  // Note: typo in the original field name (Motaker vs Mottaker)
            nySak.setOpprettet(LocalDateTime.now());
            
            // Optional fields - oppdatert will be null initially
            nySak.setUtviklerkommentar(utviklerkommentar);
            nySak.setTesterTilbakemelding(testerTilbakemelding);
            
            // Register the case with the server
            Sak registrertSak = klient.opprettSak(nySak);
                    
            if (registrertSak != null) {
                System.out.println("Case registered successfully with ID: ");
                return true;
            } else {
                controller.visError("Ukjent feil ved registrering av sak");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            controller.visError("Feil ved registrering av sak: " + e.getMessage());
            return false;
        }
    }

    /**
     * Simplified version that sets reasonable defaults for optional fields
     */
    public boolean registrerSak(String tittel, String beskrivelse, Sak.Prioritet prioritet) {
        // Get UserSession for reporter information
        String reporter = "tester"; // Default or get from session
        
        try {
            // Use default values for optional fields
            return registrerSak(
                
                tittel, 
                beskrivelse, 
                prioritet,
                1,                // Default kategoriId (you may want to change this)
                1,                // Default statusId (typically "Ny" or "Åpen" status)
                reporter,         // Current user as reporter
                "utvikler",       // Default mottaker (typically developer role)
                "",               // Empty utviklerkommentar initially
                ""                // Empty testerTilbakemelding initially
            );
        } catch (Exception e) {
            e.printStackTrace();
            controller.visError("Feil ved registrering av sak med standardverdier: " + e.getMessage());
            return false;
        }
    }
}