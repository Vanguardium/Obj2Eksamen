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
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import no.usn.objekt2eksamen.server.modell.Kategori;
import no.usn.objekt2eksamen.server.modell.Sak;
import no.usn.objekt2eksamen.server.modell.Status;
import no.usn.objekt2eksamen.server.modell.Prioritet;
import no.usn.objekt2eksamen.model.tester.TesterSok;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

public class TesterSokController implements Initializable {
    
    @FXML private TextField reporterField;
    @FXML private ComboBox<Status> statusComboBox;
    @FXML private ComboBox<Kategori> kategoriComboBox;
    @FXML private ComboBox<String> prioritetComboBox; // Changed from Prioritet to String
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    
    @FXML private TableView<Sak> sakTable;
    @FXML private TableColumn<Sak, Integer> idColumn;
    @FXML private TableColumn<Sak, String> tittelColumn;
    @FXML private TableColumn<Sak, String> beskriveleseColumn;
    @FXML private TableColumn<Sak, String> statusColumn;
    @FXML private TableColumn<Sak, String> prioritetColumn;
    @FXML private TableColumn<Sak, LocalDateTime> datoColumn;
    
    @FXML private Label resultLabel;
    
    private TesterSok model;
    private ObservableList<Sak> sakData;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configure table columns
        configureTableColumns();
        
        // Initial empty message
        resultLabel.setText("Velg søkekriterier og trykk på 'Søk'");
    }
    
    private void configureTableColumns() {
        // Use the correct property names that match the getter methods in Sak class
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id")); // Changed back to "id"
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
    
    public void setModel(TesterSok model) {
        this.model = model;
        
        // Initialize the dropdown lists
        initializeDropdowns();
    }
    
    private void initializeDropdowns() {
        if (model != null) {
            // Add "Alle" option first
            statusComboBox.getItems().add(null); // null will represent "All"
            kategoriComboBox.getItems().add(null);
            prioritetComboBox.getItems().add(null);
            
            // Add all statuses
            statusComboBox.getItems().addAll(model.getStatuses());
            
            // Add all categories
            kategoriComboBox.getItems().addAll(model.getKategorier());
            
            // Add all priorities (now as strings)
            prioritetComboBox.getItems().addAll(model.getPrioriteter());
            
            // Set cell factories to display names properly
            statusComboBox.setCellFactory(param -> new ListCell<Status>() {
                @Override
                protected void updateItem(Status item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle statuser");
                    } else {
                        setText(item.getStatusNavn());
                    }
                }
            });
            
            statusComboBox.setButtonCell(new ListCell<Status>() {
                @Override
                protected void updateItem(Status item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle statuser");
                    } else {
                        setText(item.getStatusNavn());
                    }
                }
            });
            
            kategoriComboBox.setCellFactory(param -> new ListCell<Kategori>() {
                @Override
                protected void updateItem(Kategori item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle kategorier");
                    } else {
                        setText(item.getKategoriNavn());
                    }
                }
            });
            
            kategoriComboBox.setButtonCell(new ListCell<Kategori>() {
                @Override
                protected void updateItem(Kategori item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle kategorier");
                    } else {
                        setText(item.getKategoriNavn());
                    }
                }
            });
            
            // Updated to handle String values instead of Prioritet enum
            prioritetComboBox.setCellFactory(param -> new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle prioriteter");
                    } else {
                        setText(item);
                    }
                }
            });
            
            prioritetComboBox.setButtonCell(new ListCell<String>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle prioriteter");
                    } else {
                        setText(item);
                    }
                }
            });
        }
    }
    
    @FXML
    private void handleSearch() {
        if (model == null) {
            resultLabel.setText("Error: Model not initialized");
            return;
        }
        
        // Get all search criteria
        String reporter = reporterField.getText();
        Status selectedStatus = statusComboBox.getValue();
        Kategori selectedKategori = kategoriComboBox.getValue();
        
        // FIXED: Convert prioritet string to Prioritet enum if not null
        Prioritet selectedPrioritet = null;
        String prioritetStr = prioritetComboBox.getValue();
        if (prioritetStr != null) {
            try {
                selectedPrioritet = Prioritet.valueOf(prioritetStr);
            } catch (IllegalArgumentException e) {
                // Handle invalid priority string
                System.err.println("Invalid priority: " + prioritetStr);
            }
        }
        
        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();
        
        // Search with all criteria
        List<Sak> results = model.searchSaker(reporter, selectedStatus, 
                                             selectedKategori, selectedPrioritet, 
                                             fromDate, toDate);
        
        updateTableWithResults(results);
    }
    
    @FXML
    private void handleClearFilters() {
        // Clear all filter fields
        reporterField.clear();
        statusComboBox.setValue(null);
        kategoriComboBox.setValue(null);
        prioritetComboBox.setValue(null);
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
        
        // Clear the results table as well
        sakData = FXCollections.observableArrayList();
        sakTable.setItems(sakData);
        resultLabel.setText("Velg søkekriterier og trykk på 'Søk'");
    }
    
    // In TesterSokController class - Make sure your updateTableWithResults method is safe
    private void updateTableWithResults(List<Sak> results) {
        // Create a new ObservableList from the results
        sakData = FXCollections.observableArrayList(results);
        
        // Clear any existing items and set the new data
        sakTable.getItems().clear();
        sakTable.setItems(sakData);
        
        if (results.isEmpty()) {
            resultLabel.setText("Ingen resultater funnet");
        } else {
            resultLabel.setText(results.size() + " saker funnet");
        }
    }
    
    @FXML
    private void handleBack(ActionEvent event) {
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
            
            // Clean up resources
            if (model != null) {
                model.close();
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
