package no.usn.objekt2eksamen.model.utvikler;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.*;
import no.usn.objekt2eksamen.common.modell.Kategori;
import no.usn.objekt2eksamen.common.modell.Sak;
import no.usn.objekt2eksamen.common.modell.Status;
import no.usn.objekt2eksamen.common.modell.SøkeParams;
import no.usn.objekt2eksamen.frontend.ApplicationContext;
import no.usn.objekt2eksamen.frontend.socket.Klient;

import java.time.LocalDate;
import java.util.List;

public class UtviklerEtterSok extends Application {
    private Klient klient;
    private TableView<Sak> resultTable;
    private ObservableList<Sak> resultData = FXCollections.observableArrayList();
    private ComboBox<Status> statusComboBox;
    private ComboBox<Kategori> kategoriComboBox;
    private ComboBox<String> prioritetComboBox;
    private TextField reporterField;
    private DatePicker fromDatePicker;
    private DatePicker toDatePicker;
    private String currentUsername = "utvikler"; // Placeholder, would come from login
    
    @Override
    public void start(Stage vindu) {
        // Get client
        klient = ApplicationContext.getInstance().getService(Klient.class);
        
        BorderPane panel = new BorderPane();
        panel.setPadding(new Insets(20));
        
        // Top search form
        panel.setTop(createSearchForm());
        
        // Center results table
        resultTable = createResultTable();
        panel.setCenter(resultTable);
        
        Scene scene = new Scene(panel, 800, 600);
        vindu.setTitle("Sakshåndtering - Utvikler - Søk");
        vindu.setScene(scene);
        vindu.show();
        
        // Load combo box data
        loadComboBoxData();
    }
    
    private VBox createSearchForm() {
        VBox searchForm = new VBox(10);
        searchForm.setPadding(new Insets(0, 0, 20, 0));
        
        Label headerLabel = new Label("Søk etter saker");
        headerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        
        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        
        // Reporter field
        formGrid.add(new Label("Rapportert av:"), 0, 0);
        reporterField = new TextField();
        formGrid.add(reporterField, 1, 0);
        
        // Status combobox
        formGrid.add(new Label("Status:"), 0, 1);
        statusComboBox = new ComboBox<>();
        statusComboBox.setPromptText("Velg status");
        formGrid.add(statusComboBox, 1, 1);
        
        // Category combobox
        formGrid.add(new Label("Kategori:"), 0, 2);
        kategoriComboBox = new ComboBox<>();
        kategoriComboBox.setPromptText("Velg kategori");
        formGrid.add(kategoriComboBox, 1, 2);
        
        // Priority combobox
        formGrid.add(new Label("Prioritet:"), 0, 3);
        prioritetComboBox = new ComboBox<>();
        prioritetComboBox.setPromptText("Velg prioritet");
        prioritetComboBox.getItems().addAll("HØY", "MIDDELS", "LAV");
        formGrid.add(prioritetComboBox, 1, 3);
        
        // Date range
        formGrid.add(new Label("Fra dato:"), 0, 4);
        fromDatePicker = new DatePicker();
        formGrid.add(fromDatePicker, 1, 4);
        
        formGrid.add(new Label("Til dato:"), 0, 5);
        toDatePicker = new DatePicker();
        formGrid.add(toDatePicker, 1, 5);
        
        // Search button
        Button searchButton = new Button("Søk");
        searchButton.setOnAction(e -> performSearch());
        
        Button resetButton = new Button("Tilbakestill");
        resetButton.setOnAction(e -> resetForm());
        
        HBox buttonBar = new HBox(10);
        buttonBar.getChildren().addAll(searchButton, resetButton);
        
        searchForm.getChildren().addAll(headerLabel, formGrid, buttonBar);
        return searchForm;
    }
    
    private TableView<Sak> createResultTable() {
        TableView<Sak> table = new TableView<>();
        table.setPlaceholder(new Label("Ingen saker funnet"));
        
        // Define columns
        TableColumn<Sak, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);
        
        TableColumn<Sak, String> titleCol = new TableColumn<>("Tittel");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("tittel"));
        titleCol.setPrefWidth(200);
        
        TableColumn<Sak, String> descriptionCol = new TableColumn<>("Beskrivelse");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("beskrivelse"));
        descriptionCol.setPrefWidth(200);
        
        TableColumn<Sak, String> priorityCol = new TableColumn<>("Prioritet");
        priorityCol.setCellValueFactory(new PropertyValueFactory<>("prioritet"));
        priorityCol.setPrefWidth(80);
        
        TableColumn<Sak, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cellData -> {
            Sak sak = cellData.getValue();
            try {
                return javafx.beans.binding.Bindings.createStringBinding(
                    () -> sak.getStatus().getStatusNavn()
                );
            } catch (Exception e) {
                return javafx.beans.binding.Bindings.createStringBinding(() -> "Ukjent");
            }
        });
        statusCol.setPrefWidth(100);
        
        TableColumn<Sak, String> reporterCol = new TableColumn<>("Rapportert av");
        reporterCol.setCellValueFactory(new PropertyValueFactory<>("reporter"));
        reporterCol.setPrefWidth(120);
        
        TableColumn<Sak, String> assigneeCol = new TableColumn<>("Tildelt til");
        assigneeCol.setCellValueFactory(new PropertyValueFactory<>("motaker"));
        assigneeCol.setPrefWidth(120);
        
        table.getColumns().addAll(idCol, titleCol, descriptionCol, priorityCol, 
                                 statusCol, reporterCol, assigneeCol);
        table.setItems(resultData);
        
        // Add context menu for updating status
        table.setRowFactory(tv -> {
            TableRow<Sak> row = new TableRow<>();
            ContextMenu contextMenu = new ContextMenu();
            
            MenuItem startItem = new MenuItem("Sett til Pågår");
            startItem.setOnAction(e -> updateCaseStatus(row.getItem(), 3)); // 3 is "Pågår" status ID
            
            MenuItem fixedItem = new MenuItem("Sett til Rettet");
            fixedItem.setOnAction(e -> updateCaseStatus(row.getItem(), 4)); // 4 is "Rettet" status ID
            
            contextMenu.getItems().addAll(startItem, fixedItem);
            
            row.contextMenuProperty().bind(
                javafx.beans.binding.Bindings.when(row.emptyProperty())
                    .then((ContextMenu) null)
                    .otherwise(
                        javafx.beans.binding.Bindings.when(
                            javafx.beans.binding.Bindings.createBooleanBinding(
                                () -> {
                                    Sak sak = row.getItem();
                                    return sak != null && currentUsername.equals(sak.getMotaker());
                                },
                                row.itemProperty()
                            )
                        )
                        .then(contextMenu)
                        .otherwise((ContextMenu) null)
                    )
            );
            return row;
        });
        
        return table;
    }
    
    private void loadComboBoxData() {
        try {
            // Load statuses
            List<Status> statuses = klient.hentAlleStatuser();
            if (statuses != null) {
                statusComboBox.setItems(FXCollections.observableArrayList(statuses));
                statusComboBox.setCellFactory(param -> new ListCell<Status>() {
                    @Override
                    protected void updateItem(Status item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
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
                            setText(null);
                        } else {
                            setText(item.getStatusNavn());
                        }
                    }
                });
            }
            
            // Load categories
            List<Kategori> categories = klient.hentAlleKategorier();
            if (categories != null) {
                kategoriComboBox.setItems(FXCollections.observableArrayList(categories));
                kategoriComboBox.setCellFactory(param -> new ListCell<Kategori>() {
                    @Override
                    protected void updateItem(Kategori item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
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
                            setText(null);
                        } else {
                            setText(item.getKategoriNavn());
                        }
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved lasting av søkedata: " + e.getMessage());
        }
    }
    
    private void performSearch() {
        try {
            SøkeParams searchParams = new SøkeParams();
            
            // IMPORTANT: Always set the current developer as the recipient/assignee
            // This ensures we only see cases assigned to this developer
            searchParams.setMottaker(currentUsername);
            
            // Set parameters based on form fields
            if (!reporterField.getText().isEmpty()) {
                searchParams.setReporter(reporterField.getText());
            }
            
            Status selectedStatus = statusComboBox.getValue();
            if (selectedStatus != null) {
                searchParams.setStatus(List.of(selectedStatus.getStatusId()));
            }
            
            Kategori selectedCategory = kategoriComboBox.getValue();
            if (selectedCategory != null) {
                searchParams.getKategorier().add(selectedCategory.getKategoriId());
            }
            
            String prioritet = prioritetComboBox.getValue();
            if (prioritet != null) {
                searchParams.getPriotriteter().add(Sak.Prioritet.valueOf(prioritet));
            }
            
            if (fromDatePicker.getValue() != null) {
                searchParams.setOpprettetStart(fromDatePicker.getValue().atStartOfDay());
                
                if (toDatePicker.getValue() == null) {
                    // If only from date is selected, set to date to today
                    searchParams.setOpprettetSlutt(LocalDate.now().plusDays(1).atStartOfDay());
                }
            }
            
            if (toDatePicker.getValue() != null) {
                searchParams.setOpprettetSlutt(toDatePicker.getValue().plusDays(1).atStartOfDay());
            }
            
            // Execute search
            List<Sak> results = klient.søkSaker(searchParams);
            
            resultData.clear();
            if (results != null && !results.isEmpty()) {
                resultData.addAll(results);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved søk: " + e.getMessage());
        }
    }
    
    private void updateCaseStatus(Sak sak, int statusId) {
        if (sak == null) return;
        
        // Check if this developer is assigned to this case
        if (!currentUsername.equals(sak.getMotaker())) {
            showAlert("Du kan kun oppdatere saker tildelt til deg.");
            return;
        }
        
        try {
            boolean success = klient.oppdaterStatus(sak.getId(), statusId);
            if (success) {
                // Update local data to reflect the change
                Sak updatedSak = klient.hentSak(sak.getId());
                if (updatedSak != null) {
                    // Find and update the case in our observable list
                    int index = -1;
                    for (int i = 0; i < resultData.size(); i++) {
                        if (resultData.get(i).getId() == sak.getId()) {
                            index = i;
                            break;
                        }
                    }
                    
                    if (index >= 0) {
                        resultData.set(index, updatedSak);
                    }
                    
                    showAlert("Status oppdatert for sak #" + sak.getId());
                }
            } else {
                showAlert("Kunne ikke oppdatere status for sak #" + sak.getId());
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved oppdatering av status: " + e.getMessage());
        }
    }
    
    private void resetForm() {
        reporterField.clear();
        statusComboBox.setValue(null);
        kategoriComboBox.setValue(null);
        prioritetComboBox.setValue(null);
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
        resultData.clear();
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informasjon");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
