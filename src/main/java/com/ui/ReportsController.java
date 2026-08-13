package com.ui;

import com.dao.PatientDAO;
import com.dao.PatientDAOImpl;
import com.model.Patient;
import com.model.Staff;
import com.model.ReportsStats;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.List;

/**
 * Controller class coordinating Triage Operations Reports and CSV Export.
 */
public class ReportsController {

    private final ReportsView view;
    private final Staff loggedInStaff;
    private final PatientDAO patientDAO;

    public ReportsController(ReportsView view, Staff loggedInStaff) {
        this.view = view;
        this.loggedInStaff = loggedInStaff;
        this.patientDAO = new PatientDAOImpl();

        initEventHandlers();
        applyFiltersAndLoad();
    }

    private void initEventHandlers() {
        view.getBtnRefresh().setOnAction(e -> applyFiltersAndLoad());
        view.getBtnExportCSV().setOnAction(e -> handleExportCSV());

        // ComboBox listener to toggle custom date range date pickers
        view.getCbTimeframe().getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                boolean isCustom = newVal.equalsIgnoreCase("Custom Range");
                view.getDpStart().setDisable(!isCustom);
                view.getDpEnd().setDisable(!isCustom);

                if (!isCustom) {
                    calculateDatesForTimeframe(newVal);
                }
            }
        });

        // Initialize today timeframe date bounds
        calculateDatesForTimeframe("Today");
    }

    /**
     * Dynamically calculates start/end date picker values based on timeframe dropdown.
     */
    private void calculateDatesForTimeframe(String timeframe) {
        LocalDate today = LocalDate.now();
        view.getDpEnd().setValue(today);

        switch (timeframe) {
            case "Today":
                view.getDpStart().setValue(today);
                break;
            case "Last 7 Days":
                view.getDpStart().setValue(today.minusDays(7));
                break;
            case "Last 30 Days":
                view.getDpStart().setValue(today.minusDays(30));
                break;
        }
    }

    /**
     * Executes stats queries and fetches log lists on a background thread.
     */
    private void applyFiltersAndLoad() {
        LocalDate startDate = view.getDpStart().getValue();
        LocalDate endDate = view.getDpEnd().getValue();

        if (startDate == null || endDate == null) {
            showErrorAlert("Validation Failed", "Please select valid start and end dates.");
            return;
        }

        if (startDate.isAfter(endDate)) {
            showErrorAlert("Validation Failed", "Start Date cannot be after End Date.");
            return;
        }

        // Convert LocalDates to Timestamps (Start of start day to end of end day)
        Timestamp fromTimestamp = Timestamp.valueOf(LocalDateTime.of(startDate, LocalTime.MIN));
        Timestamp toTimestamp = Timestamp.valueOf(LocalDateTime.of(endDate, LocalTime.MAX));

        Task<Void> loadTask = new Task<>() {
            private ReportsStats stats;
            private List<Patient> patientsList;

            @Override
            protected Void call() throws SQLException {
                stats = patientDAO.getReportsStats(fromTimestamp, toTimestamp);
                patientsList = patientDAO.getReportPatients(fromTimestamp, toTimestamp);
                return null;
            }

            @Override
            protected void succeeded() {
                super.succeeded();
                // Render stats and lists onto UI View charts and tables
                view.renderReports(stats, patientsList);
            }

            @Override
            protected void failed() {
                super.failed();
                showErrorAlert("Reports Loading Failed", "SQL Server error: " + getException().getMessage());
                getException().printStackTrace();
            }
        };

        new Thread(loadTask).start();
    }

    /**
     * Exports the currently displayed table rows to a standard CSV file.
     */
    private void handleExportCSV() {
        List<Patient> dataList = view.getReportTableData();
        if (dataList.isEmpty()) {
            showErrorAlert("Export Failed", "There is no data available to export in the current timeframe.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Operations Report");
        fileChooser.setInitialFileName("clinical_operations_report.csv");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files (*.csv)", "*.csv"));
        
        // Show save dialog window
        File file = fileChooser.showSaveDialog(view.getScene().getWindow());
        if (file == null) return; // Action cancelled

        Task<Boolean> exportTask = new Task<>() {
            @Override
            protected Boolean call() throws Exception {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                
                try (PrintWriter writer = new PrintWriter(file)) {
                    // 1. Write Header Column Titles
                    writer.println("Patient ID,Patient Name,Severity,Priority Score,Waiting Time,Status,Doctor,Registered At,Treatment Start,Treatment End,Completed At");

                    // 2. Write rows
                    for (Patient p : dataList) {
                        // Calculate wait time
                        long elapsedMinutes = 0;
                        if (p.getCompletedAt() != null) {
                            elapsedMinutes = (p.getCompletedAt().getTime() - p.getRegisteredAt().getTime()) / (60 * 1000);
                        } else {
                            elapsedMinutes = (System.currentTimeMillis() - p.getRegisteredAt().getTime()) / (60 * 1000);
                        }

                        String row = String.format("%d,\"%s\",\"%s\",%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                            p.getPatientId(),
                            escapeCsv(p.getFullName()),
                            p.getEmergencySeverity(),
                            p.getPriorityScore(),
                            elapsedMinutes + " mins",
                            p.getStatus(),
                            p.getDoctorName() != null ? escapeCsv(p.getDoctorName()) : "N/A",
                            p.getRegisteredAt() != null ? sdf.format(p.getRegisteredAt()) : "N/A",
                            p.getTreatmentStartTime() != null ? sdf.format(p.getTreatmentStartTime()) : "N/A",
                            p.getTreatmentEndTime() != null ? sdf.format(p.getTreatmentEndTime()) : "N/A",
                            p.getCompletedAt() != null ? sdf.format(p.getCompletedAt()) : "N/A"
                        );
                        writer.println(row);
                    }
                }
                return true;
            }
        };

        exportTask.setOnSucceeded(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Triage report successfully exported to:\n" + file.getAbsolutePath());
            alert.setTitle("CSV Export Complete");
            alert.setHeaderText(null);
            alert.showAndWait();
        });

        exportTask.setOnFailed(e -> {
            showErrorAlert("Export Failure", "Unable to write CSV file.\nDetails: " + exportTask.getException().getMessage());
        });

        new Thread(exportTask).start();
    }

    private String escapeCsv(String text) {
        if (text == null) return "";
        return text.replace("\"", "\"\"");
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
