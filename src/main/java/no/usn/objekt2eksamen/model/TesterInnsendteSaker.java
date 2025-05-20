package no.usn.objekt2eksamen.model;


import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.controller.TesterInnsendteSakerController;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;



public class TesterInnsendteSaker implements SideBehandler {
    private Parent view;
    private List<Sak> saker;
    
    public TesterInnsendteSaker() {
        loadSaker();
        try {
            // Load the FXML file for the view
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/testerinnsendtesaker-view.fxml"));
            view = loader.load();
            
            // Pass the saker list to the controller
            TesterInnsendteSakerController controller = loader.getController();
            controller.setSaker(saker);
            
        } catch (IOException e) {
            e.printStackTrace();
            // Create a fallback view if loading fails
            BorderPane fallbackView = new BorderPane();
            Label errorLabel = new Label("Error loading innsendte saker view: " + e.getMessage());
            fallbackView.setCenter(errorLabel);
            view = fallbackView;
        }
    }
    
    private void loadSaker() {
        saker = new ArrayList<>();
        try (Connection connection = DbUtil.getConnection()) {
            Statusdao statusDao = new Statusdao(connection);
            Sakdao sakDao = new Sakdao(connection, statusDao);
            saker = sakDao.getAll();
            // In a real application, you could filter cases by the current tester's username
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public List<Sak> getSaker() {
        return saker;
    }
    
    @Override
    public Parent getView() {
        return view;
    }
}
