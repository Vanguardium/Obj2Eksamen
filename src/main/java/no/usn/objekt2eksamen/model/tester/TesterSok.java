package no.usn.objekt2eksamen.model.tester;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.server.dao.Kategoridao;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Kategori;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.Status;
import no.usn.objekt2eksamen.controller.TesterSokController;
import no.usn.objekt2eksamen.model.SideBehandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class TesterSok implements SideBehandler {
    private Parent view;
    private Connection connection;
    private Sakdao sakDao;
    private Statusdao statusDao;
    private Kategoridao kategoriDao;
    
    public TesterSok() {
        initializeDatabase();
        initializeView();
    }
    
    // Oppretter databaseforbindelsen og Dao-ene
    private void initializeDatabase() {
        try {
            connection = DbUtil.getConnection();
            statusDao = new Statusdao(connection);
            kategoriDao = new Kategoridao(connection);
            sakDao = new Sakdao(connection, statusDao);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Could not connect to database: " + e.getMessage());
        }
    }
    
    // Laster saker fra databasen og lagrer dem i en liste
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
    
    // Får statusene fra databasen
    public List<Status> getStatuses() {
        try {
            if (statusDao != null) {
                return statusDao.getAll();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    // Får kategoriene fra databasen
    public List<Kategori> getKategorier() {
        try {
            if (kategoriDao != null) {
                return kategoriDao.getAll();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }
    
    // Får prioritetene fra databasen
    public List<String> getPrioriteter() {
        List<String> prioriteter = new ArrayList<>();
        
        try {
            if (connection != null) {
                String query = "SELECT DISTINCT prioritet FROM sak WHERE prioritet IS NOT NULL ORDER BY prioritet";
                
                try (java.sql.PreparedStatement stmt = connection.prepareStatement(query);
                     java.sql.ResultSet rs = stmt.executeQuery()) {
                    
                    while (rs.next()) {
                        String prioritet = rs.getString("prioritet");
                        if (prioritet != null && !prioritet.trim().isEmpty()) {
                            prioriteter.add(prioritet);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        // Hvis ingen prioriteringer ble funnet, legg til standardverdier
        if (prioriteter.isEmpty()) {
            prioriteter.add("Høy");
            prioriteter.add("Medium");
            prioriteter.add("Lav");
        }
        
        return prioriteter;
    }
    
    public List<Sak> searchSaker(String reporter, Status status,
                           Kategori kategori, String prioritet,
                           LocalDate fromDate, LocalDate toDate) {
        
        List<Sak> allSaker = new ArrayList<>();
        List<Sak> results = new ArrayList<>();
        
        try {
            if (sakDao != null) {
                allSaker = sakDao.getAll();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return results;
        }
        
        LocalDateTime fromDateTime = fromDate != null ? 
            LocalDateTime.of(fromDate, LocalTime.MIDNIGHT) : null;
        
        LocalDateTime toDateTime = toDate != null ? 
            LocalDateTime.of(toDate, LocalTime.MAX) : null;
        
        for (Sak sak : allSaker) {
            boolean matchesReporter = reporter == null || reporter.trim().isEmpty() ||
                (sak.getReporter() != null && sak.getReporter().toLowerCase().contains(reporter.toLowerCase()));
            
            boolean matchesStatus = status == null || 
                (sak.getStatus() != null && sak.getStatus().getStatusId() == status.getStatusId());
            
            boolean matchesKategori = kategori == null || 
                (sak.getKategori() != null && sak.getKategori().getKategoriId() == kategori.getKategoriId());
            
            boolean matchesPrioritet = prioritet == null || prioritet.isEmpty() || 
                (sak.getPrioritet() != null && sak.getPrioritet().toString().equals(prioritet));
            
            boolean matchesFromDate = fromDateTime == null || 
                (sak.getOpprettet() != null && !sak.getOpprettet().isBefore(fromDateTime));
            
            boolean matchesToDate = toDateTime == null || 
                (sak.getOpprettet() != null && !sak.getOpprettet().isAfter(toDateTime));
            
            // Legger til sak i resultatlisten hvis alle kriteriene er oppfylt
            if (matchesReporter && matchesStatus && matchesKategori && 
                matchesPrioritet && matchesFromDate && matchesToDate) {
                results.add(sak);
            }
        }
        
        return results;
    }
    
    public List<Sak> searchSaker(String searchTerm) {
        return searchSaker(searchTerm, null, null, null, null, null);
    }
    
    @Override
    public Parent getView() {
        return view;
    }
    
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
