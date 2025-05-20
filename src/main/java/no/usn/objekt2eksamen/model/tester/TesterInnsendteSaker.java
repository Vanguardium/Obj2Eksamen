package no.usn.objekt2eksamen.model.tester;


import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.controller.TesterInnsendteSakerController;
import no.usn.objekt2eksamen.model.SideBehandler;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;



public class TesterInnsendteSaker implements SideBehandler {
    private Parent view;
    private List<Sak> saker;
    private Connection connection;
    private Sakdao sakDao;
    
    public TesterInnsendteSaker() {
        initializeDatabase();
        loadSaker();
        initializeView();
    }
    
    // Oppretter databaseforbindelsen og sakDao
    private void initializeDatabase() {
        try {
            connection = DbUtil.getConnection();
            Statusdao statusDao = new Statusdao(connection);
            sakDao = new Sakdao(connection, statusDao);
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Klarte ikke å koble til databasen: " + e.getMessage());
        }
    }
    
    // Laster saker fra databasen og lagrer dem i en liste
    private void loadSaker() {
        saker = new ArrayList<>();
        try {
            if (sakDao != null) {
                saker = sakDao.getAll();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void initializeView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/testerinnsendtesaker-view.fxml"));
            view = loader.load();
            
            // Sender saker til controlleren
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
    
    // Tilgang til data, blir hentet av controlleren
    public List<Sak> getSaker() {
        return saker;
    }
    
    @Override
    public Parent getView() {
        return view;
    }
    
    // Clean up resources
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
