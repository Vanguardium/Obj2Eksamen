package no.usn.objekt2eksamen.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.server.dao.Sakdao;
import no.usn.objekt2eksamen.server.dao.Statusdao;
import no.usn.objekt2eksamen.server.konfigurasjon.DbUtil;
import no.usn.objekt2eksamen.server.modell.Sak;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

public class TesterInnsendteSakerController implements Initializable {
    
    @FXML
    private TableView<Sak> sakTable;
    
    @FXML
    private TableColumn<Sak, Integer> idColumn;
    
    @FXML
    private TableColumn<Sak, String> tittelColumn;
    
    @FXML
    private TableColumn<Sak, String> beskriveleseColumn;
    
    @FXML
    private TableColumn<Sak, String> statusColumn;
    
    @FXML
    private TableColumn<Sak, String> prioritetColumn;
    
    @FXML
    private TableColumn<Sak, LocalDateTime> datoColumn;
    
    private Connection connection;
    private Sakdao sakDao;
    private ObservableList<Sak> sakData;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            // Establish database connection
            connection = DbUtil.getConnection();
            Statusdao statusDao = new Statusdao(connection);
            sakDao = new Sakdao(connection, statusDao);
            
            // Configure the table columns
            idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            tittelColumn.setCellValueFactory(new PropertyValueFactory<>("tittel"));
            beskriveleseColumn.setCellValueFactory(new PropertyValueFactory<>("beskrivelse"));
            statusColumn.setCellValueFactory(cellData -> {
                if (cellData.getValue().getStatus() != null) {
                    return javafx.beans.binding.Bindings.createStringBinding(
                            () -> cellData.getValue().getStatus().getStatusNavn());
                }
                return javafx.beans.binding.Bindings.createStringBinding(() -> "N/A");
            });
            prioritetColumn.setCellValueFactory(cellData -> 
                javafx.beans.binding.Bindings.createStringBinding(
                    () -> cellData.getValue().getPrioritet() != null ? 
                          cellData.getValue().getPrioritet().toString() : "N/A"));
            datoColumn.setCellValueFactory(new PropertyValueFactory<>("opprettet"));
            
            // Load initial data
            loadSaker();
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Could not connect to database: " + e.getMessage());
        }
    }
    
    public void setSaker(List<Sak> saker) {
        this.sakData = FXCollections.observableArrayList(saker);
        if (sakTable != null) {
            sakTable.setItems(sakData);
        }
    }
    
    private void loadSaker() {
        try {
            List<Sak> saker = sakDao.getAll();
            sakData = FXCollections.observableArrayList(saker);
            sakTable.setItems(sakData);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleUserSelection(ActionEvent event) {
        // Handle back button click - go back to the main Tester view
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/tester-view.fxml"));
            Parent testerView = loader.load();
            
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(testerView);
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    // Clean up database connection when controller is no longer needed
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
