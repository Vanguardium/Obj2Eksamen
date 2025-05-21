package no.usn.objekt2eksamen.model.tester;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.server.modell.Kategori;
import no.usn.objekt2eksamen.server.modell.Prioritet;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.Status;
import no.usn.objekt2eksamen.server.modell.SøkeParams;
import no.usn.objekt2eksamen.controller.TesterSokController;
import no.usn.objekt2eksamen.model.SideBehandler;
import no.usn.objekt2eksamen.kommunikasjon.ServerKlient;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TesterSok implements SideBehandler {
    private Parent view;
    private ServerKlient serverKlient;

    public TesterSok() {
        initializeServerConnection();
        initializeView();
    }

    // Connect to server using ServerKlient instead of database
    private void initializeServerConnection() {
        try {
            serverKlient = ServerKlient.getInstance();
            if (!serverKlient.isConnected()) {
                serverKlient.connectToServer();
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Could not connect to server: " + e.getMessage());
        }
    }

    // Initialize view for search functionality
    private void initializeView() {
        try {
            String fxmlPath = "/no/usn/objekt2eksamen/frontend/view/testersok-view.fxml";

            if (getClass().getResource(fxmlPath) == null) {
                throw new IOException("FXML file not found: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            view = loader.load();

            TesterSokController controller = loader.getController();
            if (controller != null) {
                controller.setModel(this);
            } else {
                throw new IOException("No controller was found in the FXML file");
            }

        } catch (IOException e) {
            e.printStackTrace();
            BorderPane fallbackView = new BorderPane();
            Label errorLabel = new Label("Error loading søk view: " + e.getMessage());
            fallbackView.setCenter(errorLabel);
            view = fallbackView;
        }
    }

    // Get statuses from server instead of database
    public List<Status> getStatuses() {
        try {
            if (serverKlient != null && serverKlient.isConnected()) {
                return serverKlient.getStatuses();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    // Get categories from server instead of database
    public List<Kategori> getKategorier() {
        try {
            if (serverKlient != null && serverKlient.isConnected()) {
                return serverKlient.getKategorier();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    // Get priorities from server instead of database
    public List<String> getPrioriteter() {
        try {
            if (serverKlient != null && serverKlient.isConnected()) {
                return serverKlient.getPrioriteter();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Default values if server fails
        List<String> defaultPrioriteter = new ArrayList<>();
        defaultPrioriteter.add("HØY");
        defaultPrioriteter.add("MEDIUM");
        defaultPrioriteter.add("LAV");
        return defaultPrioriteter;
    }

    // Search cases with criteria using server
    // Update your search method to handle Prioritet objects
    public List<Sak> searchSaker(String reporter, Status status,
                                 Kategori kategori, String prioritet,
                                 LocalDate fromDate, LocalDate toDate) {

        if (serverKlient == null || !serverKlient.isConnected()) {
            return new ArrayList<>();
        }

        try {
            // Convert String to Prioritet enum if needed
            Prioritet prioritet = null;
            if (prioritetStr != null && !prioritetStr.isEmpty()) {
                try {
                    prioritet = Prioritet.valueOf(prioritetStr);
                } catch (IllegalArgumentException e) {
                    System.err.println("Invalid priority value: " + prioritetStr);
                    // Continue with null prioritet
                }
            }
            
            // Convert dates to LocalDateTime for the search
            LocalDateTime fromDateTime = fromDate != null ?
                    LocalDateTime.of(fromDate, LocalTime.MIDNIGHT) : null;

            LocalDateTime toDateTime = toDate != null ?
                    LocalDateTime.of(toDate, LocalTime.MAX) : null;

            // Create search parameters object
            SøkeParams params = new SøkeParams(
                    List.of(Sak.Prioritet.valueOf(prioritet)),     //TODO: bruk enum         // Priority as string
                    reporter,
                    null,// Reporter name
                    List.of(kategori.getKategoriId()),               // Category object
                    List.of(status.getStatusId()),                 // Status object
                    fromDateTime,           // From date
                    toDateTime,
                    fromDateTime,              //TODO: skill mellom opprettet og oppdatert
                    toDateTime
            );

            // Use ServerKlient to perform the search
            return serverKlient.searchSaker(params);

        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public List<Sak> searchSaker(String searchTerm) {
        return searchSaker(searchTerm, null, null, null, null, null);
    }

    @Override
    public Parent getView() {
        return view;
    }

    public void close() {
        // No need to close connection - that's handled by ServerKlient
    }
}
