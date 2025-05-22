package no.usn.objekt2eksamen.model.utvikler;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import no.usn.objekt2eksamen.common.modell.Bruker;
import no.usn.objekt2eksamen.common.modell.Sak;
import no.usn.objekt2eksamen.common.modell.Status;
import no.usn.objekt2eksamen.common.modell.SøkeParams;
import no.usn.objekt2eksamen.frontend.ApplicationContext;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.model.SideBehandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
    private List<String> utviklere = new ArrayList<>();


    public Utvikler() {
        this.klient = ApplicationContext.getInstance().getService(Klient.class);
        loadStatuses();
        loadUtviklere();

        this.currentUsername = utviklere.isEmpty() ? "utvikler" : utviklere.get(0);
    }

    private void loadStatuses() {
        try {
            this.statusList = klient.hentAlleStatuser();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved henting av statuser: " + e.getMessage());
        }
    }


    private void loadUtviklere() {
        try {
            List<Bruker> brukere = klient.hentBruker();
            if (brukere != null && !brukere.isEmpty()) {
                // FIlter for å hente utviklere
                utviklere = brukere.stream()
                        .filter(bruker -> "UTVIKLER".equalsIgnoreCase(bruker.getRolle()))
                        .map(Bruker::getBrukernavn)
                        .collect(Collectors.toList());

                if (utviklere.isEmpty()) {
                    utviklere.add("utvikler");
                }
            } else {
                utviklere.add("utvikler");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved henting av utviklere: " + e.getMessage());
            utviklere.add("utvikler");
        }
    }


    @Override
    public Parent getView() {
        mainPane = new BorderPane();

        Label headerLabel = new Label("Utvikler - Mine tildelte saker");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        createCaseTable();

        HBox buttonPanel = createButtonPanel();

        VBox topPanel = new VBox(10);
        topPanel.setPadding(new Insets(20));
        topPanel.getChildren().addAll(headerLabel, buttonPanel);

        mainPane.setTop(topPanel);
        mainPane.setCenter(caseTable);

        lastInnSaker();

        return mainPane;
    }


    private void createCaseTable() {
        caseTable = new TableView<>();
        caseTable.setPlaceholder(new Label("Ingen saker funnet"));
        caseTable.setEditable(false);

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
        priorityCol.setPrefWidth(75);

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
        reporterCol.setPrefWidth(85);

        TableColumn<Sak, Void> actionsCol = new TableColumn<>("Handlinger");
        actionsCol.setPrefWidth(200);
        actionsCol.setCellFactory(column -> {
            return new TableCell<Sak, Void>() {
                private final Button startBtn = new Button("Sett til Pågår");
                private final Button fixedBtn = new Button("Sett til Rettet");
                private final HBox pane = new HBox(5, startBtn, fixedBtn);

                {
                    startBtn.setOnAction(event -> {
                        Sak sak = getTableView().getItems().get(getIndex());
                        updateCaseStatus(sak, 3); // Sett til Pågår
                    });

                    fixedBtn.setOnAction(event -> {
                        Sak sak = getTableView().getItems().get(getIndex());
                        utviklerKommentarSkriv(sak); // Prompt for comment before setting to Rettet
                    });

                    pane.setPadding(new Insets(3));
                }

                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);

                    if (empty) {
                        setGraphic(null);
                    } else {
                        Sak sak = getTableView().getItems().get(getIndex());
                        if (sak != null && currentUsername.equals(sak.getMotaker())) {
                            setGraphic(pane);
                        } else {
                            setGraphic(null);
                        }
                    }
                }
            };
        });

        caseTable.getColumns().addAll(idCol, titleCol, descriptionCol, priorityCol, statusCol, reporterCol, actionsCol);
        caseTable.setItems(caseData);
    }


    private HBox createButtonPanel() {
        HBox buttonPanel = new HBox(10);
        buttonPanel.setPadding(new Insets(5));

        HBox leftButtons = new HBox(10);
        Button refreshBtn = new Button("Oppdater");
        refreshBtn.setOnAction(e -> lastInnSaker());

        Button backBtn = new Button("Tilbake");
        backBtn.setOnAction(e -> goBack());

        leftButtons.getChildren().addAll(refreshBtn, backBtn);

        //Brukernavn velger
        HBox rightControls = new HBox(10);
        rightControls.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);

        Label userLabel = new Label("Velg utvikler:");
        ComboBox<String> userSelector = new ComboBox<>();
        userSelector.setItems(FXCollections.observableArrayList(utviklere));
        userSelector.setValue(currentUsername);

        userSelector.setOnAction(event -> {
            currentUsername = userSelector.getValue();
            lastInnSaker();
        });

        rightControls.getChildren().addAll(userLabel, userSelector);

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        buttonPanel.getChildren().addAll(leftButtons, spacer, rightControls);
        return buttonPanel;
    }


    private void lastInnSaker() {
        try {
            SøkeParams søkeparams = new SøkeParams();
            søkeparams.setMottaker(currentUsername);

            caseData.clear();

            List<Sak> cases = klient.søkSaker(søkeparams);
            if (cases != null && !cases.isEmpty()) {
                // legger bare til saker som er tildelt bruker
                for (Sak sak : cases) {
                    if (sak.getMotaker() != null && sak.getMotaker().equals(currentUsername)) {
                        caseData.add(sak);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved henting av saker: " + e.getMessage());
        }
    }


    private void updateCaseStatus(Sak sak, int statusId) {
        if (sak == null) {
            return;
        }

        // Sjekker om bruker er tildelt saken
        if (!currentUsername.equals(sak.getMotaker())) {
            showAlert("Du kan kun oppdatere saker tildelt til deg.");
            return;
        }

        try {
            String statusName = "status";
            for (Status status : statusList) {
                if (status.getStatusId() == statusId) {
                    statusName = status.getStatusNavn();
                    break;
                }
            }


            if (!showConfirmation("Bekreft statusendring",
                    "Er du sikker på at du vil sette sak #" + sak.getId() +
                            " til status \"" + statusName + "\"?")) {
                return;
            }


            boolean success = klient.oppdaterStatus(sak.getId(), statusId);

            if (success) {

                Sak updatedSak = klient.hentSak(sak.getId());
                if (updatedSak != null) {

                    int index = -1;
                    for (int i = 0; i < caseData.size(); i++) {
                        if (caseData.get(i).getId() == sak.getId()) {
                            index = i;
                            break;
                        }
                    }

                    if (index >= 0) {
                        caseData.set(index, updatedSak);
                        caseTable.refresh();
                    }

                    showAlert("Status oppdatert til \"" + statusName + "\" for sak #" + sak.getId());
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

            FXMLLoader mainViewLoader = new FXMLLoader(getClass().getResource(
                    "/no/usn/objekt2eksamen/frontend/view/mainapplication-view.fxml"));
            Parent mainView = mainViewLoader.load();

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

    private boolean showConfirmation(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        ButtonType jaKnapp = new ButtonType("Ja");
        ButtonType neiKnapp = new ButtonType("Nei", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(jaKnapp, neiKnapp);

        return alert.showAndWait().orElse(neiKnapp) == jaKnapp;
    }


    private void utviklerKommentarSkriv(Sak sak) {
        if (sak == null) {
            return;
        }

        if (!currentUsername.equals(sak.getMotaker())) {
            showAlert("Du kan kun oppdatere saker tildelt til deg.");
            return;
        }

        // Dialog for utviklerkommentar
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Utviklerkommentar");
        dialog.setHeaderText("Skriv en kommentar for sak #" + sak.getId() + " før den settes til Rettet");

        ButtonType okButtonType = new ButtonType("OK", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okButtonType, ButtonType.CANCEL);

        // Setter opp layout for dialog
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextArea commentArea = new TextArea();
        commentArea.setPrefWidth(400);
        commentArea.setPrefHeight(200);
        
        // Viser tidligere kommentar hvis den finnes
        if (sak.getUtviklerkommentar() != null && !sak.getUtviklerkommentar().isEmpty()) {
            commentArea.setText(sak.getUtviklerkommentar());
        }
        
        grid.add(new Label("Kommentar:"), 0, 0);
        grid.add(commentArea, 1, 0);

        dialog.getDialogPane().setContent(grid);

        Node okButton = dialog.getDialogPane().lookupButton(okButtonType);
        okButton.setDisable(false);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == okButtonType) {
                return commentArea.getText();
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(comment -> {
            // Oppdaterer utviklerkommentar og setter status til Rettet
            try {
                boolean commentSuccess = klient.oppdaterUtviklerkommentar(sak.getId(), comment);
                if (commentSuccess) {
                    updateCaseStatus(sak, 4);
                } else {
                    showAlert("Kunne ikke oppdatere utviklerkommentaren for sak " + sak.getId());
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Feil ved oppdatering av utviklerkommentar: " + e.getMessage());
            }
        });
    }
}
