package com.ui;

import com.dao.PatientDAO;
import com.dao.PatientDAOImpl;
import com.model.Patient;
import com.model.Staff;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Controller class coordinating Patient Records search, filters, and detail modals.
 */
public class PatientRecordsController {

    private final PatientRecordsView view;
    private final Staff loggedInStaff;
    private final PatientDAO patientDAO;

    public PatientRecordsController(PatientRecordsView view, Staff loggedInStaff) {
        this.view = view;
        this.loggedInStaff = loggedInStaff;
        this.patientDAO = new PatientDAOImpl();

        initEventHandlers();
        loadRecordsData();
    }

    private void initEventHandlers() {
        view.getBtnSearch().setOnAction(e -> loadRecordsData());
        view.getBtnViewDetails().setOnAction(e -> handleViewDetails());

        // Listen to table selection to toggle details button
        view.getTableRecords().getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            view.getBtnViewDetails().setDisable(newSel == null);
        });

        // Trigger search on search-field Enter key
        view.getTxtSearch().setOnAction(e -> loadRecordsData());
    }

    /**
     * Executes queries asynchronously to refresh the archive listings.
     */
    private void loadRecordsData() {
        String query = view.getTxtSearch().getText();
        String status = view.getCbStatus().getValue();
        String severity = view.getCbSeverity().getValue();

        Task<List<Patient>> searchTask = new Task<>() {
            @Override
            protected List<Patient> call() throws SQLException {
                return patientDAO.searchPatients(query, status, severity);
            }
        };

        searchTask.setOnSucceeded(e -> {
            view.renderRecords(searchTask.getValue());
        });

        searchTask.setOnFailed(e -> {
            Throwable ex = searchTask.getException();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Unable to query records archive.\nDetails: " + ex.getMessage());
            alert.showAndWait();
            ex.printStackTrace();
        });

        new Thread(searchTask).start();
    }

    /**
     * Launches a structured detailed dialog showing full vital signs, triage scores,
     * system registration metadata, and consultation notes.
     */
    private void handleViewDetails() {
        Patient p = view.getTableRecords().getSelectionModel().getSelectedItem();
        if (p == null) return;

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Clinical File - Patient Details");
        dialog.setHeaderText("Patient: " + p.getFullName() + " (ID: #" + p.getPatientId() + ")");

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().add(ButtonType.CLOSE);
        dialogPane.setPrefWidth(550);

        // Layout
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(10));

        // 1. Demographics Section
        GridPane demoGrid = createSectionGrid("Demographics & Information");
        demoGrid.addRow(0, new Label("Gender:"), new Label(p.getGender()), new Label("Age:"), new Label(String.valueOf(p.getAge())));
        demoGrid.addRow(1, new Label("Phone:"), new Label(p.getPhone()), new Label("Status:"), new Label(p.getStatus().toUpperCase()));
        demoGrid.addRow(2, new Label("Symptom:"), new Label(p.getEmergencyType()));
        
        // 2. Vital Signs Section
        GridPane vitalGrid = createSectionGrid("Vital Signs (At Admission)");
        vitalGrid.addRow(0, new Label("Heart Rate:"), new Label(p.getHeartRate() + " BPM"), new Label("SpO2:"), new Label(p.getSpO2() + "%"));
        vitalGrid.addRow(1, new Label("Blood Pressure:"), new Label(p.getSystolicBP() + "/" + p.getDiastolicBP() + " mmHg"), new Label("Temperature:"), new Label(p.getTemperature() + " °C"));
        vitalGrid.addRow(2, new Label("Respiratory Rate:"), new Label(p.getRespiratoryRate() + " Breaths/min"));

        // 3. Acuity Scores
        GridPane scoreGrid = createSectionGrid("Clinical Priority Scoring (Academic Simulation)");
        scoreGrid.addRow(0, new Label("Severity Score:"), new Label(String.valueOf(p.getSeverityScore())), new Label("Age Risk Score:"), new Label(String.valueOf(p.getAgeRiskScore())));
        scoreGrid.addRow(1, new Label("Vitals Instability:"), new Label(String.valueOf(p.getVitalInstabilityScore())), new Label("Wait Escalation:"), new Label(String.valueOf(p.getWaitingTimeScore())));
        Label lblTotal = new Label("Total Score: " + p.getPriorityScore() + " (" + p.getEmergencySeverity().toUpperCase() + ")");
        lblTotal.setStyle("-fx-font-weight: bold; -fx-text-fill: #e63946; -fx-font-size: 13px;");
        scoreGrid.add(lblTotal, 0, 2, 4, 1);

        // 4. Operational Logs
        GridPane logGrid = createSectionGrid("Operational Timeline Logs");
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        logGrid.addRow(0, new Label("Registered:"), new Label(p.getRegisteredAt() != null ? sdf.format(p.getRegisteredAt()) : "N/A"));
        logGrid.addRow(1, new Label("Treatment Start:"), new Label(p.getTreatmentStartTime() != null ? sdf.format(p.getTreatmentStartTime()) : "Not Started"));
        logGrid.addRow(2, new Label("Completed At:"), new Label(p.getCompletedAt() != null ? sdf.format(p.getCompletedAt()) : "Not Completed"));
        
        // 5. Consultation & Physician Assignment notes
        VBox consultBox = new VBox(5);
        Label lblTitle = new Label("Consultation Logs");
        lblTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a; -fx-font-size: 12px;");
        
        String dr = p.getDoctorName() != null ? p.getDoctorName() : "No physician assigned.";
        Label lblDr = new Label("Assigned Doctor: " + dr);
        lblDr.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        
        TextArea txtNotes = new TextArea(p.getTreatmentNotes() != null ? p.getTreatmentNotes() : "No clinical notes recorded.");
        txtNotes.setEditable(false);
        txtNotes.setPrefHeight(80);
        txtNotes.setWrapText(true);
        txtNotes.setStyle("-fx-font-family: sans-serif; -fx-font-size: 12px;");

        consultBox.getChildren().addAll(lblTitle, lblDr, txtNotes);

        layout.getChildren().addAll(demoGrid, vitalGrid, scoreGrid, logGrid, consultBox);
        dialogPane.setContent(layout);
        dialog.showAndWait();
    }

    private GridPane createSectionGrid(String headerTitle) {
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(5);
        grid.setPadding(new Insets(5, 0, 10, 0));
        grid.setStyle("-fx-border-color: transparent transparent #cbd5e1 transparent; -fx-border-width: 0 0 1 0;");

        Label lblHeader = new Label(headerTitle.toUpperCase());
        lblHeader.setStyle("-fx-font-weight: bold; -fx-text-fill: #0f172a; -fx-font-size: 11px; -fx-letter-spacing: 0.5px;");
        grid.add(lblHeader, 0, 0, 4, 1);
        
        // Offset rows by 1 for the header
        RowConstraints rowHeader = new RowConstraints();
        grid.getRowConstraints().add(rowHeader);

        ColumnConstraints col1 = new ColumnConstraints(120);
        ColumnConstraints col2 = new ColumnConstraints(140);
        ColumnConstraints col3 = new ColumnConstraints(120);
        ColumnConstraints col4 = new ColumnConstraints(140);
        grid.getColumnConstraints().addAll(col1, col2, col3, col4);

        return grid;
    }
}
