package no.usn.objekt2eksamen.model.tester;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.frontend.socket.Klient; // Changed import
import no.usn.objekt2eksamen.server.kommunikasjon.KommandoMelding; // Add this import
import no.usn.objekt2eksamen.controller.TesterSokController;
import no.usn.objekt2eksamen.model.SideBehandler;
import no.usn.objekt2eksamen.server.modell.Kategori;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.Status;
import no.usn.objekt2eksamen.server.modell.SøkeParams;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class TesterSok implements SideBehandler {
    private Parent view;
    private Klient klient; // Changed from ServerKlient

    public TesterSok() {
        initializeServerConnection();
        initializeView();
    }

    // Connect to server using Klient instead of ServerKlient
    private void initializeServerConnection() {
        try {
            klient = new Klient(); // Create new instance instead of getting singleton
            if (!klient.kobleOpp()) { // Use kobleOpp instead of connectToServer
                throw new IOException("Failed to connect to server");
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
            if (klient != null) {
                KommandoMelding svar = klient.sendKommando(
                    KommandoMelding.Kommando.HENT_STATUSER, 
                    null
                );
                
                if (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
                    @SuppressWarnings("unchecked")
                    List<Status> statuses = (List<Status>) svar.getPayload();
                    return statuses;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    // Get categories from server instead of database
    public List<Kategori> getKategorier() {
        try {
            if (klient != null) {
                KommandoMelding svar = klient.sendKommando(
                    KommandoMelding.Kommando.HENT_KATEGORIER, 
                    null
                );
                
                if (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
                    @SuppressWarnings("unchecked")
                    List<Kategori> kategorier = (List<Kategori>) svar.getPayload();
                    return kategorier;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    // Get priorities from server instead of database
    public List<String> getPrioriteter() {
        try {
            if (klient != null) {
                KommandoMelding svar = klient.sendKommando(
                    KommandoMelding.Kommando.HENT_PRIORITETER, 
                    null
                );
                
                if (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
                    @SuppressWarnings("unchecked")
                    List<String> prioriteter = (List<String>) svar.getPayload();
                    return prioriteter;
                }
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
    public List<Sak> searchSaker(String reporter, Status status,
                                 Kategori kategori, String prioritet,
                                 LocalDate fromDate, LocalDate toDate) {
        try {
            SøkeParams params = new SøkeParams();
            params.setReporter(reporter);
            
            if (status != null) {
                List<Integer> statusIds = new ArrayList<>();
                statusIds.add(status.getStatusId());
                params.setStatus(statusIds);
            }
            
            if (kategori != null) {
                List<Integer> kategoriIds = new ArrayList<>();
                kategoriIds.add(kategori.getKategoriId());
                params.setKategorier(kategoriIds);
            }
            
            if (prioritet != null && !prioritet.isEmpty()) {
                List<Sak.Prioritet> prioriteter = new ArrayList<>();
                prioriteter.add(Sak.Prioritet.valueOf(prioritet));
                params.setPriotriteter(prioriteter);
            }
            
            LocalDateTime fromDateTime = fromDate != null ? 
                LocalDateTime.of(fromDate, LocalTime.MIDNIGHT) : null;
            
            LocalDateTime toDateTime = toDate != null ? 
                LocalDateTime.of(toDate, LocalTime.MAX) : null;
            
            params.setOpprettetStart(fromDateTime);
            params.setOpprettetSlutt(toDateTime);

            // Use Klient to perform the search
            KommandoMelding svar = klient.sendKommando(
                KommandoMelding.Kommando.SOK_SAKER, 
                params
            );
            
            if (svar != null && svar.getKommando() == KommandoMelding.Kommando.SUKSESS) {
                @SuppressWarnings("unchecked")
                List<Sak> saker = (List<Sak>) svar.getPayload();
                return saker;
            }
            return new ArrayList<>();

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
        if (klient != null) {
            klient.kobleNed(); // Use kobleNed instead of close
        }
    }
}
