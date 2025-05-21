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
import javafx.util.Callback;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.model.tester.TesterSok;

import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ResourceBundle;

public class TesterSokController implements Initializable, KlientAware {
    
    @FXML private TextField reporterField;
    @FXML private ComboBox<Object> statusComboBox;    // Changed to Object
    @FXML private ComboBox<Object> kategoriComboBox;  // Changed to Object
    @FXML private ComboBox<String> prioritetComboBox; 
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    
    @FXML private TableView<Object> sakTable;         // Changed to Object
    @FXML private TableColumn<Object, Integer> idColumn;
    @FXML private TableColumn<Object, String> tittelColumn;
    @FXML private TableColumn<Object, String> beskriveleseColumn;
    @FXML private TableColumn<Object, String> statusColumn;
    @FXML private TableColumn<Object, String> prioritetColumn;
    @FXML private TableColumn<Object, LocalDateTime> datoColumn;
    
    @FXML private Label resultLabel;
    
    private TesterSok model;
    private ObservableList<Object> sakData;
    private Klient klient;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configure table columns
        configureTableColumns();
        
        // Initial empty message
        resultLabel.setText("Velg søkekriterier og trykk på 'Søk'");
    }
    
    @Override
    public void setKlient(Klient klient) {
        this.klient = klient;
    }
    
    private void configureTableColumns() {
        // Use property access via reflection for safety
        idColumn.setCellValueFactory(createSafeCellValueFactory("getId", -1));
        tittelColumn.setCellValueFactory(createSafeCellValueFactory("getTittel", ""));
        beskriveleseColumn.setCellValueFactory(createSafeCellValueFactory("getBeskrivelse", ""));
        
        // Use cell factories for complex properties
        statusColumn.setCellValueFactory(cellData -> {
            Object sak = cellData.getValue();
            return javafx.beans.binding.Bindings.createStringBinding(() -> {
                try {
                    Object status = getPropertyValue(sak, "getStatus");
                    if (status != null) {
                        return getPropertyValue(status, "getStatusNavn").toString();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return "N/A";
            });
        });
        
        prioritetColumn.setCellValueFactory(cellData -> {
            Object sak = cellData.getValue();
            return javafx.beans.binding.Bindings.createStringBinding(() -> {
                try {
                    Object prioritet = getPropertyValue(sak, "getPrioritet");
                    if (prioritet != null) {
                        return prioritet.toString();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
                return "N/A";
            });
        });
        
        datoColumn.setCellValueFactory(createSafeCellValueFactory("getOpprettet", null));
    }
    
    // Safe cell value factory using reflection
    private <T> Callback<TableColumn.CellDataFeatures<Object, T>, javafx.beans.value.ObservableValue<T>> 
            createSafeCellValueFactory(String getterName, T defaultValue) {
        
        return cellData -> {
            Object rowObject = cellData.getValue();
            return javafx.beans.binding.Bindings.createObjectBinding(() -> {
                try {
                    Method getter = rowObject.getClass().getMethod(getterName);
                    @SuppressWarnings("unchecked")
                    T value = (T) getter.invoke(rowObject);
                    return value != null ? value : defaultValue;
                } catch (Exception e) {
                    return defaultValue;
                }
            });
        };
    }
    
    // Helper method to get property values using reflection
    private Object getPropertyValue(Object obj, String getterName) {
        try {
            if (obj == null) return null;
            Method getter = obj.getClass().getMethod(getterName);
            return getter.invoke(obj);
        } catch (Exception e) {
            return null;
        }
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
            
            // Add all priorities
            prioritetComboBox.getItems().addAll(model.getPrioriteter());
            
            // Set cell factories to display names properly
            statusComboBox.setCellFactory(param -> new ListCell<Object>() {
                @Override
                protected void updateItem(Object item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle statuser");
                    } else {
                        try {
                            // Get status name using reflection
                            Method getNameMethod = item.getClass().getMethod("getStatusNavn");
                            setText((String) getNameMethod.invoke(item));
                        } catch (Exception e) {
                            setText(item.toString());
                        }
                    }
                }
            });
            
            statusComboBox.setButtonCell(new ListCell<Object>() {
                @Override
                protected void updateItem(Object item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle statuser");
                    } else {
                        try {
                            Method getNameMethod = item.getClass().getMethod("getStatusNavn");
                            setText((String) getNameMethod.invoke(item));
                        } catch (Exception e) {
                            setText(item.toString());
                        }
                    }
                }
            });
            
            kategoriComboBox.setCellFactory(param -> new ListCell<Object>() {
                @Override
                protected void updateItem(Object item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle kategorier");
                    } else {
                        try {
                            Method getNameMethod = item.getClass().getMethod("getKategoriNavn");
                            setText((String) getNameMethod.invoke(item));
                        } catch (Exception e) {
                            setText(item.toString());
                        }
                    }
                }
            });
            
            kategoriComboBox.setButtonCell(new ListCell<Object>() {
                @Override
                protected void updateItem(Object item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Alle kategorier");
                    } else {
                        try {
                            Method getNameMethod = item.getClass().getMethod("getKategoriNavn");
                            setText((String) getNameMethod.invoke(item));
                        } catch (Exception e) {
                            setText(item.toString());
                        }
                    }
                }
            });
            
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
        Object selectedStatus = statusComboBox.getValue();
        Object selectedKategori = kategoriComboBox.getValue();
        String prioritetStr = prioritetComboBox.getValue();
        
        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();
        
        // Search with all criteria
        List<Object> results = model.searchSaker(reporter, selectedStatus, 
                                              selectedKategori, prioritetStr, 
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
    
    private void updateTableWithResults(List<Object> results) {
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

/**
 * Interface for controllers that need Klient access
 */
//interface KlientAware {
//    void setKlient(Klient klient);
//}
