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
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.model.tester.TesterInnsendteSaker;

import java.io.IOException;
import java.net.URL;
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
    
    private ObservableList<Sak> sakData;
    private TesterInnsendteSaker model;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configure the table columns
        configureTableColumns();
    }
    
    private void configureTableColumns() {
        // Use the correct property names that match the getter methods in Sak class
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id")); // Change from "sakId" to "id"
        tittelColumn.setCellValueFactory(new PropertyValueFactory<>("tittel"));
        beskriveleseColumn.setCellValueFactory(new PropertyValueFactory<>("beskrivelse"));
        
        // Use cell value factories with explicit property access for complex properties
        statusColumn.setCellValueFactory(cellData -> {
            Sak sak = cellData.getValue();
            if (sak != null && sak.getStatus() != null) {
                return javafx.beans.binding.Bindings.createStringBinding(
                        () -> sak.getStatus().getStatusNavn());
            }
            return javafx.beans.binding.Bindings.createStringBinding(() -> "N/A");
        });
        
        prioritetColumn.setCellValueFactory(cellData -> {
            Sak sak = cellData.getValue();
            return javafx.beans.binding.Bindings.createStringBinding(
                () -> sak != null && sak.getPrioritet() != null ? 
                      sak.getPrioritet().toString() : "N/A");
        });
        
        datoColumn.setCellValueFactory(new PropertyValueFactory<>("opprettet"));
    }
    
    // This is called by the model to set itself and update the view with data
    public void setModel(TesterInnsendteSaker model) {
        this.model = model;
        updateTableData();
    }
    
    // Update table with data from the model
    private void updateTableData() {
        if (model != null) {
            List<Sak> saker = model.getSaker();
            sakData = FXCollections.observableArrayList(saker);
            sakTable.setItems(sakData);
        }
    }
    
    // This is a simplified version that can still be used if needed
    public void setSaker(List<Sak> saker) {
        this.sakData = FXCollections.observableArrayList(saker);
        if (sakTable != null) {
            sakTable.setItems(sakData);
        }
    }
    
    @FXML
    private void handleUserSelection(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/no/usn/objekt2eksamen/frontend/view/tester-view.fxml"));
            Parent testerView = loader.load();
            
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            
            // Preserve the current window dimensions
            double currentWidth = stage.getScene().getWidth();
            double currentHeight = stage.getScene().getHeight();
            Scene scene = new Scene(testerView, currentWidth, currentHeight);
            
            stage.setScene(scene);
            stage.show();
            
            // Clean up the model's resources
            if (model != null) {
                model.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleRefresh() {
        if (model != null) {
            model.refreshSaker();
            updateTableData();
        }
    }
}