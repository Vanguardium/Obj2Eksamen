package no.usn.objekt2eksamen.model.utvikler;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import no.usn.objekt2eksamen.common.modell.Sak;
import no.usn.objekt2eksamen.common.modell.Status;
import no.usn.objekt2eksamen.common.modell.SøkeParams;
import no.usn.objekt2eksamen.frontend.ApplicationContext;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.model.SideBehandler;

import java.util.List;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import java.io.IOException;

public class Utvikler implements SideBehandler {
    private BorderPane mainPane;
    private TableView<Sak> caseTable;
    private ObservableList<Sak> caseData = FXCollections.observableArrayList();
    private Klient klient;
    private String currentUsername;
    private List<Status> statusList;
    
    public Utvikler() {
        this.klient = ApplicationContext.getInstance().getService(Klient.class);
        // Placeholder username - in a real application this would come from login
        this.currentUsername = "utvikler"; 
        loadStatuses();
    }
    
    private void loadStatuses() {
        try {
            this.statusList = klient.hentAlleStatuser();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved henting av statuser: " + e.getMessage());
        }
    }
    
    @Override
    public Parent getView() {
        mainPane = new BorderPane();
        
        // Lager overskrift
        Label headerLabel = new Label("Utvikler Dashboard");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        
        // Create table for assigned cases
        createCaseTable();
        
        // Button panel
        HBox buttonPanel = createButtonPanel();
        
        // Main layout
        VBox topPanel = new VBox(10);
        topPanel.setPadding(new Insets(20));
        topPanel.getChildren().addAll(headerLabel, buttonPanel);
        
        mainPane.setTop(topPanel);
        mainPane.setCenter(caseTable);
        
        // Load initial data - default to showing assigned cases
        loadAssignedCases();
        
        return mainPane;
    }
    
    private void createCaseTable() {
        caseTable = new TableView<>();
        caseTable.setPlaceholder(new Label("Ingen saker funnet"));
        caseTable.setEditable(false);
        
        // Define columns
        TableColumn<Sak, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);
        
        TableColumn<Sak, String> titleCol = new TableColumn<>("Tittel");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("tittel"));
        titleCol.setPrefWidth(200);
        
        TableColumn<Sak, String> descriptionCol = new TableColumn<>("Beskrivelse");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("beskrivelse"));
        descriptionCol.setPrefWidth(300);
        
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
        
        // Add context menu for updating status
        caseTable.setRowFactory(tv -> {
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
                    .otherwise(contextMenu)
            );
            return row;
        });
        
        caseTable.getColumns().addAll(idCol, titleCol, descriptionCol, priorityCol, statusCol, reporterCol);
        caseTable.setItems(caseData);
    }
    
    private HBox createButtonPanel() {
        HBox buttonPanel = new HBox(10);
        
        Button assignedCasesBtn = new Button("Mine tildelte saker");
        assignedCasesBtn.setOnAction(e -> loadAssignedCases());
        
        Button refreshBtn = new Button("Oppdater");
        refreshBtn.setOnAction(e -> loadAssignedCases());
        
        Button backBtn = new Button("Tilbake");
        backBtn.setOnAction(e -> goBack());
        
        buttonPanel.getChildren().addAll(assignedCasesBtn, refreshBtn, backBtn);
        return buttonPanel;
    }
    
    private void loadAssignedCases() {
        try {
            SøkeParams searchParams = new SøkeParams();
            searchParams.setMottaker(currentUsername);
            
            // Clear existing data first
            caseData.clear();
            
            List<Sak> cases = klient.søkSaker(searchParams);
            if (cases != null && !cases.isEmpty()) {
                caseData.addAll(cases);
            } else {
                // Don't show an alert for no cases, just update the table to be empty
                // The TableView will show its placeholder text
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved henting av saker: " + e.getMessage());
        }
    }
    
    private void updateCaseStatus(Sak sak, int statusId) {
        if (sak == null) return;
        
        // Verify this developer is assigned to the case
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
                    for (int i = 0; i < caseData.size(); i++) {
                        if (caseData.get(i).getId() == sak.getId()) {
                            index = i;
                            break;
                        }
                    }
                    
                    if (index >= 0) {
                        caseData.set(index, updatedSak);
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
    
    private void goBack() {
        try {
            // Load the main application view
            FXMLLoader mainViewLoader = new FXMLLoader(getClass().getResource(
                    "/no/usn/objekt2eksamen/frontend/view/mainapplication-view.fxml"));
            Parent mainView = mainViewLoader.load();
            
            // Get current stage and set the main application view
            Stage stage = (Stage) mainPane.getScene().getWindow();
            stage.getScene().setRoot(mainView);
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Feil ved navigering tilbake til hovedsiden: " + e.getMessage());
        }
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informasjon");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

