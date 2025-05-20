package no.usn.objekt2eksamen.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.util.StringConverter;
import no.usn.objekt2eksamen.model.leder.Leder;
import no.usn.objekt2eksamen.model.tester.Tester;
import no.usn.objekt2eksamen.model.utvikler.Utvikler;
import no.usn.objekt2eksamen.server.dao.BrukerDao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Bruker;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    @FXML
    private StackPane contentArea;
    
    @FXML
    private ComboBox<Bruker> userComboBox;
    
    private Connection connection;
    private BrukerDao brukerDao;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            // Oppretter databaseforbindelsen
            connection = DbUtil.getConnection();
            brukerDao = new BrukerDao(connection);
            
            // Henter brukere fra databasen
            List<Bruker> brukere = brukerDao.getAll();
            
            // Setter brukerne i ComboBox
            ObservableList<Bruker> observableBrukere = FXCollections.observableArrayList(brukere);
            userComboBox.setItems(observableBrukere);
            
            // Viser brukerene
            userComboBox.setCellFactory(param -> new ListCell<Bruker>() {
                @Override
                protected void updateItem(Bruker bruker, boolean empty) {
                    super.updateItem(bruker, empty);
                    setText(empty || bruker == null ? "" : bruker.getBrukernavn());
                }
            });
            
            userComboBox.setButtonCell(new ListCell<Bruker>() {
                @Override
                protected void updateItem(Bruker bruker, boolean empty) {
                    super.updateItem(bruker, empty);
                    setText(empty || bruker == null ? "" : bruker.getBrukernavn());
                }
            });
            
            userComboBox.setPromptText("Velg bruker");
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Kunne ikke koble til databasen: " + e.getMessage());
        }
    }

    public void loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Node page = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public void loadView(Parent view) {
        contentArea.getChildren().clear();
        contentArea.getChildren().add(view);
    }
    
    @FXML
    private void handleUserSelection(ActionEvent event) {
        Bruker selectedBruker = userComboBox.getValue();
        if (selectedBruker != null) {
            String rolle = selectedBruker.getRolle().toLowerCase();
            switch (rolle) {
                case "leder":
                    goToLeder();
                    break;
                case "utvikler":
                    goToUtvikler();
                    break;
                case "tester":
                    goToTester();
                    break;
            }
        }
    }
    
    // Metoder for navigasjon
    // Hver metode laster inn en ny side basert på brukerens valg
    @FXML
    private void goToLeder() {
        Leder leder = new Leder();
        loadView(leder.getView());
    }
    
    @FXML
    private void goToUtvikler() {
        Utvikler utvikler = new Utvikler();
        loadView(utvikler.getView());
    }
    
    @FXML
    private void goToTester() {
        Tester tester = new Tester();
        loadView(tester.getView());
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