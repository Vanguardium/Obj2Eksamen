package no.usn.objekt2eksamen.model.leder;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import no.usn.objekt2eksamen.common.modell.Bruker;
import no.usn.objekt2eksamen.common.modell.Sak;
import no.usn.objekt2eksamen.common.modell.Status;
import no.usn.objekt2eksamen.common.modell.SøkeParams;
import no.usn.objekt2eksamen.frontend.ApplicationContext;
import no.usn.objekt2eksamen.frontend.socket.Klient;
import no.usn.objekt2eksamen.model.SideBehandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;

/**
 * Implementerer ledergrensesnittet for sakshåndteringssystemet.
 * Lar ledere se alle saker, tildele saker til utviklere, tildele mislykkede saker på nytt, og lukke løste saker.
 */
public class Leder implements SideBehandler {
    private BorderPane mainPane;
    private TableView<Sak> caseTable;
    private ObservableList<Sak> caseData = FXCollections.observableArrayList();
    private Klient klient;
    private List<Status> statusList;
    private List<String> utviklere = new ArrayList<>();

    /**
     * Konstruktør som initialiserer ledergrensesnittet.
     * Henter statuser og utviklere fra server.
     */
    public Leder() {
        this.klient = ApplicationContext.getInstance().getService(Klient.class);
        loadStatuses();
        loadUtviklere();
    }

    /**
     * Laster inn alle tilgjengelige statustyper fra serveren.
     */
    private void loadStatuses() {
        try {
            this.statusList = klient.hentAlleStatuser();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved henting av statuser: " + e.getMessage());
        }
    }

    /**
     * Henter liste over utviklere fra serveren.
     */
    private void loadUtviklere() {
        try {
            List<Bruker> brukere = klient.hentBruker();
            if (brukere != null && !brukere.isEmpty()) {
                // Filter for å hente utviklere
                utviklere = brukere.stream()
                        .filter(bruker -> "UTVIKLER".equalsIgnoreCase(bruker.getRolle()))
                        .map(Bruker::getBrukernavn)
                        .collect(Collectors.toList());
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved henting av utviklere: " + e.getMessage());
        }
    }

    /**
     * Implementerer getView fra SideBehandler.
     * Bygger hovedgrensesnittet for ledersiden.
     *
     * @return JavaFX Parent med hele ledergrensesnittet
     */
    @Override
    public Parent getView() {
        mainPane = new BorderPane();

        Label headerLabel = new Label("Leder - Sakshåndtering");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        createCaseTable();

        HBox buttonPanel = createButtonPanel();

        VBox topPanel = new VBox(10);
        topPanel.setPadding(new Insets(20));
        topPanel.getChildren().addAll(headerLabel, buttonPanel);

        mainPane.setTop(topPanel);
        mainPane.setCenter(caseTable);

        lastInnAlleSaker();

        return mainPane;
    }

    /**
     * Oppretter tabellen som viser saker.
     */
    private void createCaseTable() {
        caseTable = new TableView<>();
        caseTable.setPlaceholder(new Label("Ingen saker funnet"));
        caseTable.setEditable(false);

        TableColumn<Sak, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(50);

        TableColumn<Sak, String> titleCol = new TableColumn<>("Tittel");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("tittel"));
        titleCol.setPrefWidth(180);

        TableColumn<Sak, String> descriptionCol = new TableColumn<>("Beskrivelse");
        descriptionCol.setCellValueFactory(new PropertyValueFactory<>("beskrivelse"));
        descriptionCol.setPrefWidth(280);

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

        TableColumn<Sak, String> developerCol = new TableColumn<>("Tildelt til");
        developerCol.setCellValueFactory(new PropertyValueFactory<>("motaker"));
        developerCol.setPrefWidth(85);

        TableColumn<Sak, String> reporterCol = new TableColumn<>("Rapportert av");
        reporterCol.setCellValueFactory(new PropertyValueFactory<>("reporter"));
        reporterCol.setPrefWidth(85);

        TableColumn<Sak, Void> actionsCol = new TableColumn<>("Handlinger");
        actionsCol.setPrefWidth(240);
        actionsCol.setCellFactory(column -> {
            return new TableCell<Sak, Void>() {
                private final Button assignBtn = new Button("Tildel");
                private final Button reassignBtn = new Button("Tildel på nytt");
                private final Button closeBtn = new Button("Lukk sak");
                private final HBox pane = new HBox(5, assignBtn, reassignBtn, closeBtn);

                {
                    assignBtn.setOnAction(event -> {
                        Sak sak = getTableView().getItems().get(getIndex());
                        assignCaseToDeveloper(sak);
                    });

                    reassignBtn.setOnAction(event -> {
                        Sak sak = getTableView().getItems().get(getIndex());
                        reassignFailedCase(sak);
                    });

                    closeBtn.setOnAction(event -> {
                        Sak sak = getTableView().getItems().get(getIndex());
                        closeResolvedCase(sak);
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
                        if (sak != null) {
                            setGraphic(pane);

                            // Enable or disable buttons based on case status
                            int statusId = sak.getStatusId();

                            // Tildel knapp - enabled for nye saker (status 1)
                            assignBtn.setDisable(statusId != 1);

                            // Tildel på nytt knapp - enabled for mislykkede saker (status 5)
                            reassignBtn.setDisable(statusId != 5);

                            // Lukk sak knapp - enabled for rettede saker (status 4)
                            closeBtn.setDisable(statusId != 4);
                        } else {
                            setGraphic(null);
                        }
                    }
                }
            };
        });

        caseTable.getColumns().addAll(idCol, titleCol, descriptionCol, priorityCol, statusCol, developerCol, reporterCol, actionsCol);
        caseTable.setItems(caseData);
    }

    /**
     * Bygger knappepanelet med kontroller for grensesnittet.
     *
     * @return HBox med kontrollknapper
     */
    private HBox createButtonPanel() {
        HBox buttonPanel = new HBox(10);
        buttonPanel.setPadding(new Insets(5));

        HBox leftButtons = new HBox(10);
        Button refreshBtn = new Button("Oppdater");
        refreshBtn.setOnAction(e -> lastInnAlleSaker());

        Button backBtn = new Button("Tilbake");
        backBtn.setOnAction(e -> goBack());

        ComboBox<String> filterStatus = new ComboBox<>();
        filterStatus.setPromptText("Filter etter status");
        filterStatus.getItems().add("Alle saker");

        if (statusList != null) {
            statusList.forEach(status -> filterStatus.getItems().add(status.getStatusNavn()));
        }

        filterStatus.setOnAction(event -> {
            String selected = filterStatus.getValue();
            if (selected != null) {
                if (selected.equals("Alle saker")) {
                    lastInnAlleSaker();
                } else {
                    filtrerEtterStatus(selected);
                }
            }
        });

        leftButtons.getChildren().addAll(refreshBtn, backBtn, filterStatus);

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        buttonPanel.getChildren().addAll(leftButtons, spacer);
        return buttonPanel;
    }

    /**
     * Viser saker filtrert etter status.
     */
    private void filtrerEtterStatus(String statusNavn) {
        try {
            SøkeParams søkeparams = new SøkeParams();

            // Finn statusId basert på statusnavn
            for (Status status : statusList) {
                if (status.getStatusNavn().equals(statusNavn)) {
                    List<Integer> statusIds = new ArrayList<>();
                    statusIds.add(status.getStatusId());
                    søkeparams.setStatus(statusIds);
                    break;
                }
            }

            caseData.clear();
            List<Sak> cases = klient.søkSaker(søkeparams);
            if (cases != null && !cases.isEmpty()) {
                caseData.addAll(cases);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved filtrering av saker: " + e.getMessage());
        }
    }

    /**
     * Laster inn alle saker.
     */
    private void lastInnAlleSaker() {
        try {
            caseData.clear();
            List<Sak> cases = klient.hentAlleSaker();
            if (cases != null && !cases.isEmpty()) {
                caseData.addAll(cases);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved henting av saker: " + e.getMessage());
        }
    }

    /**
     * Tildeler en sak til en utvikler.
     *
     * @param sak Saken som skal tildeles
     */
    private void assignCaseToDeveloper(Sak sak) {
        if (sak == null) {
            return;
        }

        // Sjekk at saken har status "Ny"
        if (sak.getStatusId() != 1) {
            showAlert("Kan bare tildele nye saker (status: Ny).");
            return;
        }

        if (utviklere.isEmpty()) {
            showAlert("Ingen utviklere tilgjengelig.");
            return;
        }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Tildel sak til utvikler");
        dialog.setHeaderText("Velg utvikler for sak #" + sak.getId() + ": " + sak.getTittel());

        // Sett opp ComboBox med utviklere
        ComboBox<String> developerCombo = new ComboBox<>(FXCollections.observableArrayList(utviklere));
        developerCombo.setPromptText("Velg utvikler");

        VBox dialogContent = new VBox(10);
        dialogContent.getChildren().add(developerCombo);
        dialogContent.setPadding(new Insets(20, 10, 10, 10));

        dialog.getDialogPane().setContent(dialogContent);

        ButtonType assignButtonType = new ButtonType("Tildel", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(assignButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == assignButtonType && developerCombo.getValue() != null) {
                return developerCombo.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(developer -> {
            try {
                boolean success = klient.tildelSakTilUtvikler(sak.getId(), developer);
                if (success) {
                    lastInnAlleSaker();
                    showAlert("Sak #" + sak.getId() + " tildelt til " + developer);
                } else {
                    showAlert("Kunne ikke tildele sak.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Feil ved tildeling av sak: " + e.getMessage());
            }
        });
    }

    /**
     * Tildeler en mislykket sak på nytt til en utvikler.
     *
     * @param sak Saken som skal tildeles på nytt
     */
    private void reassignFailedCase(Sak sak) {
        if (sak == null) {
            return;
        }

        // Sjekk at saken har status "Mislykket"
        if (sak.getStatusId() != 5) {
            showAlert("Kan bare tildele på nytt mislykkede saker (status: Mislykket).");
            return;
        }

        if (utviklere.isEmpty()) {
            showAlert("Ingen utviklere tilgjengelig.");
            return;
        }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Tildel mislykket sak på nytt");
        dialog.setHeaderText("Velg utvikler for sak #" + sak.getId() + ": " + sak.getTittel());

        // Sett opp ComboBox med utviklere
        ComboBox<String> developerCombo = new ComboBox<>(FXCollections.observableArrayList(utviklere));
        developerCombo.setPromptText("Velg utvikler");

        VBox dialogContent = new VBox(10);
        dialogContent.getChildren().add(developerCombo);
        dialogContent.setPadding(new Insets(20, 10, 10, 10));

        dialog.getDialogPane().setContent(dialogContent);

        ButtonType reassignButtonType = new ButtonType("Tildel på nytt", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(reassignButtonType, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == reassignButtonType && developerCombo.getValue() != null) {
                return developerCombo.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(developer -> {
            try {
                // Oppdater mottaker og sett status til "Tildelt"
                boolean updateMottakerSuccess = klient.oppdaterMottaker(sak.getId(), developer);
                boolean updateStatusSuccess = klient.oppdaterStatus(sak.getId(), 2); // Sett til "Tildelt"

                if (updateMottakerSuccess && updateStatusSuccess) {
                    lastInnAlleSaker();
                    showAlert("Sak #" + sak.getId() + " tildelt på nytt til " + developer);
                } else {
                    showAlert("Kunne ikke tildele sak på nytt.");
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Feil ved ny tildeling av sak: " + e.getMessage());
            }
        });
    }

    /**
     * Lukker en løst sak.
     *
     * @param sak Saken som skal lukkes
     */
    private void closeResolvedCase(Sak sak) {
        if (sak == null) {
            return;
        }

        // Sjekk at saken har status "Rettet"
        if (sak.getStatusId() != 4) {
            showAlert("Kan bare lukke rettede saker (status: Rettet).");
            return;
        }

        if (!showConfirmation("Bekreft lukking av sak",
                "Er du sikker på at du vil lukke sak #" + sak.getId() + ": " + sak.getTittel() + "?")) {
            return;
        }

        try {
            // Oppdater status til "Lukket"
            boolean success = klient.oppdaterStatus(sak.getId(), 7); // Sett til "Lukket"

            if (success) {
                lastInnAlleSaker();
                showAlert("Sak #" + sak.getId() + " er nå lukket");
            } else {
                showAlert("Kunne ikke lukke sak.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Feil ved lukking av sak: " + e.getMessage());
        }
    }

    /**
     * Navigerer tilbake til hovedvisningen.
     */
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

    /**
     * Viser informasjonsmelding til brukeren.
     *
     * @param message Melding som skal vises
     */
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informasjon");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Viser bekreftelsesdialog og returnerer brukerens valg.
     *
     * @param title Tittel på dialogen
     * @param message Melding i dialogen
     * @return true hvis brukeren bekrefter, false ellers
     */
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
}

