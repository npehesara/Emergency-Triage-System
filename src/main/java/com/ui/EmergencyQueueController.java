package com.ui;

import com.dao.PatientDAO;
import com.dao.PatientDAOImpl;
import com.datastructure.MaxHeap;
import com.model.Patient;
import com.model.Staff;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

/**
 * Controller class managing the Live Emergency Queue and Max-Heap logic.
 */
public class EmergencyQueueController {

    private final EmergencyQueueView view;
    private final Staff loggedInStaff;
    private final PatientDAO patientDAO;
    
    private MaxHeap heap;
    private Patient selectedPatient;

    private javafx.animation.Timeline escalationTimeline;

    public EmergencyQueueController(EmergencyQueueView view, Staff loggedInStaff) {
        this.view = view;
        this.loggedInStaff = loggedInStaff;
        this.patientDAO = new PatientDAOImpl();
        this.heap = new MaxHeap();

        view.setController(this);
        initEventHandlers();
        loadQueueData();
        startEscalationTimer();
    }

    /**
     * Attaches click listeners and table selection listeners.
     */
    private void initEventHandlers() {
        view.getBackButton().setOnAction(e -> handleBack());
        view.getLogoutButton().setOnAction(e -> handleLogout());
        view.getCallPatientButton().setOnAction(e -> handleCallPatient());
        view.getUpdatePriorityButton().setOnAction(e -> handleUpdatePriority());

        // Listen to table selection row updates
        view.getTableQueue().getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedPatient = newSelection;
                view.getLblSelectedPatientName().setText(selectedPatient.getFullName());
                view.getUpdatePriorityButton().setDisable(false);
            } else {
                clearSelection();
            }
        });
    }

    /**
     * Resets the override selection fields.
     */
    private void clearSelection() {
        selectedPatient = null;
        view.getLblSelectedPatientName().setText("No Patient Selected");
        view.getUpdatePriorityButton().setDisable(true);
    }

    /**
     * Queries all patients in 'Waiting' status from SQL Server
     * and rebuilds the custom Max-Heap.
     */
    private void loadQueueData() {
        view.getCallPatientButton().setDisable(true);
        
        Task<List<Patient>> loadTask = new Task<>() {
            @Override
            protected List<Patient> call() throws SQLException {
                return patientDAO.getWaitingPatients();
            }
        };

        loadTask.setOnSucceeded(e -> {
            List<Patient> patients = loadTask.getValue();
            
            // Reinitialize custom Max-Heap and insert patients
            heap = new MaxHeap();
            for (Patient p : patients) {
                heap.insert(p);
            }

            renderView();
            clearSelection();
        });

        loadTask.setOnFailed(e -> {
            Throwable ex = loadTask.getException();
            showErrorAlert("Loading Error", "Unable to load triage queue from SQL Server.\n" + ex.getMessage());
            ex.printStackTrace();
        });

        new Thread(loadTask).start();
    }

    /**
     * Updates the UI using elements from the Max-Heap.
     */
    private void renderView() {
        Patient root = heap.peek();
        List<Patient> sortedList = heap.getSortedPatients();
        String heapDebug = formatHeapArray(heap);

        view.renderQueue(root, sortedList, heapDebug);
    }

    /**
     * Extracts the highest priority patient from the Max-Heap,
     * updates their status to 'In Treatment' in the database, and refreshes the queue.
     */
    /**
     * Extracts the highest priority patient from the Max-Heap,
     * updates their status to 'In Treatment' in the database, and redirects to the Treatment room.
     */
    private void handleCallPatient() {
        Patient nextPatient = heap.peek();
        if (nextPatient == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, 
            "Call patient \"" + nextPatient.getFullName() + "\" into treatment?\n" +
            "Acuity Level: " + nextPatient.getEmergencySeverity().toUpperCase() + "\n" +
            "Priority Score: " + nextPatient.getPriorityScore(),
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Queue Action - Call Patient");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                // Extract from heap
                heap.extractMax();

                // Run SQL update task in background
                Task<Boolean> callTask = new Task<>() {
                    @Override
                    protected Boolean call() throws SQLException {
                        // Set status to In Treatment, CompletedAt to null
                        return patientDAO.updatePatientStatus(nextPatient.getPatientId(), "In Treatment", null);
                    }
                };

                callTask.setOnSucceeded(e -> {
                    if (callTask.getValue()) {
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Patient Called");
                        alert.setHeaderText(null);
                        alert.setContentText("Patient \"" + nextPatient.getFullName() + "\" has been called. Redirecting to treatment room.");
                        alert.showAndWait();
                        
                        // Switch to Treatment Room instantly!
                        MainApp.getInstance().showTreatmentScreen(loggedInStaff, nextPatient);
                    } else {
                        showErrorAlert("Database Failure", "Unable to update patient status in SQL Server.");
                    }
                });

                callTask.setOnFailed(e -> {
                    Throwable ex = callTask.getException();
                    showErrorAlert("Database Connection Failure", "SQL Server update failed.\n" + ex.getMessage());
                    ex.printStackTrace();
                });

                new Thread(callTask).start();
            }
        });
    }

    /**
     * Opens a clinical re-evaluation dialog to update vital signs and recalculate scores.
     */
    private void handleUpdatePriority() {
        if (selectedPatient == null) return;

        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle("Re-Evaluate Triage Priority");
        dialog.setHeaderText("Clinical Priority Re-Evaluation\nPatient: " + selectedPatient.getFullName() + " (ID: #" + selectedPatient.getPatientId() + ")");

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogPane.setPrefWidth(400);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(10));

        TextField txtHR = new TextField(String.valueOf(selectedPatient.getHeartRate()));
        TextField txtSpO2 = new TextField(String.valueOf(selectedPatient.getSpO2()));
        TextField txtSystolicBP = new TextField(String.valueOf(selectedPatient.getSystolicBP()));
        TextField txtDiastolicBP = new TextField(String.valueOf(selectedPatient.getDiastolicBP()));
        TextField txtTemp = new TextField(String.valueOf(selectedPatient.getTemperature()));
        TextField txtRR = new TextField(String.valueOf(selectedPatient.getRespiratoryRate()));

        ComboBox<String> cbSeverity = new ComboBox<>(javafx.collections.FXCollections.observableArrayList("Critical", "Urgent", "Moderate", "Low"));
        cbSeverity.setValue(selectedPatient.getEmergencySeverity());
        cbSeverity.setMaxWidth(Double.MAX_VALUE);

        grid.addRow(0, new Label("Heart Rate (BPM):"), txtHR);
        grid.addRow(1, new Label("SpO2 (%):"), txtSpO2);
        grid.addRow(2, new Label("Systolic BP (mmHg):"), txtSystolicBP);
        grid.addRow(3, new Label("Diastolic BP (mmHg):"), txtDiastolicBP);
        grid.addRow(4, new Label("Temperature (°C):"), txtTemp);
        grid.addRow(5, new Label("Respiratory Rate:"), txtRR);
        grid.addRow(6, new Label("Severity Level:"), cbSeverity);

        dialogPane.setContent(grid);
        javafx.application.Platform.runLater(txtHR::requestFocus);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    int hr = Integer.parseInt(txtHR.getText().trim());
                    int spo2 = Integer.parseInt(txtSpO2.getText().trim());
                    int sbp = Integer.parseInt(txtSystolicBP.getText().trim());
                    int dbp = Integer.parseInt(txtDiastolicBP.getText().trim());
                    double temp = Double.parseDouble(txtTemp.getText().trim());
                    int rr = Integer.parseInt(txtRR.getText().trim());
                    String severity = cbSeverity.getValue();

                    if (hr < 0 || hr > 300) throw new IllegalArgumentException("Heart Rate must be between 0 and 300 BPM.");
                    if (spo2 < 0 || spo2 > 100) throw new IllegalArgumentException("SpO2 must be between 0 and 100%.");
                    if (sbp < 0 || sbp > 300 || dbp < 0 || dbp > 300) throw new IllegalArgumentException("Blood Pressure values must be between 0 and 300 mmHg.");
                    if (temp < 20.0 || temp > 45.0) throw new IllegalArgumentException("Temperature must be between 20.0 and 45.0 °C.");
                    if (rr < 0 || rr > 100) throw new IllegalArgumentException("Respiratory Rate must be between 0 and 100 breaths/min.");

                    Patient updated = new Patient();
                    updated.setPatientId(selectedPatient.getPatientId());
                    updated.setFullName(selectedPatient.getFullName());
                    updated.setAge(selectedPatient.getAge());
                    updated.setRegisteredAt(selectedPatient.getRegisteredAt());
                    updated.setHeartRate(hr);
                    updated.setSpO2(spo2);
                    updated.setSystolicBP(sbp);
                    updated.setDiastolicBP(dbp);
                    updated.setTemperature(temp);
                    updated.setRespiratoryRate(rr);
                    updated.setEmergencySeverity(severity);

                    return updated;
                } catch (NumberFormatException e) {
                    showErrorAlert("Validation Failed", "Please enter valid numeric values for all clinical vitals.");
                } catch (IllegalArgumentException e) {
                    showErrorAlert("Validation Failed", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(updatedPatient -> {
            int oldScore = selectedPatient.getPriorityScore();

            com.service.PatientService service = new com.service.PatientService();
            long elapsedMinutes = (System.currentTimeMillis() - updatedPatient.getRegisteredAt().getTime()) / (60 * 1000);
            service.recalculatePriorityWithEscalation(updatedPatient, elapsedMinutes);
            int newScore = updatedPatient.getPriorityScore();
            updatedPatient.setLastPriorityUpdate(new Timestamp(System.currentTimeMillis()));

            Task<Boolean> saveTask = new Task<>() {
                @Override
                protected Boolean call() throws SQLException {
                    return patientDAO.reEvaluatePatient(updatedPatient);
                }
            };

            saveTask.setOnSucceeded(e -> {
                if (saveTask.getValue()) {
                    selectedPatient.setHeartRate(updatedPatient.getHeartRate());
                    selectedPatient.setSpO2(updatedPatient.getSpO2());
                    selectedPatient.setSystolicBP(updatedPatient.getSystolicBP());
                    selectedPatient.setDiastolicBP(updatedPatient.getDiastolicBP());
                    selectedPatient.setTemperature(updatedPatient.getTemperature());
                    selectedPatient.setRespiratoryRate(updatedPatient.getRespiratoryRate());
                    selectedPatient.setEmergencySeverity(updatedPatient.getEmergencySeverity());
                    selectedPatient.setSeverityScore(updatedPatient.getSeverityScore());
                    selectedPatient.setVitalInstabilityScore(updatedPatient.getVitalInstabilityScore());
                    selectedPatient.setAgeRiskScore(updatedPatient.getAgeRiskScore());
                    selectedPatient.setWaitingTimeScore(updatedPatient.getWaitingTimeScore());
                    selectedPatient.setPriorityScore(newScore);
                    selectedPatient.setLastPriorityUpdate(updatedPatient.getLastPriorityUpdate());

                    heap.updatePriority(selectedPatient.getPatientId(), newScore);
                    renderView();
                    clearSelection();

                    int diff = newScore - oldScore;
                    String direction = diff >= 0 ? "increased" : "decreased";
                    String alertMsg = String.format("Clinical Priority Re-Evaluated.\nOld Priority: %d\nNew Priority: %d\nPriority %s by %d.",
                        oldScore, newScore, direction, Math.abs(diff));

                    if (!heap.isEmpty() && heap.peek().getPatientId() == updatedPatient.getPatientId()) {
                        alertMsg += "\n\n★ Patient moved to Priority Position #1";
                    }

                    Alert alert = new Alert(Alert.AlertType.INFORMATION, alertMsg);
                    alert.setTitle("Priority Re-Evaluated");
                    alert.setHeaderText(null);
                    alert.showAndWait();
                } else {
                    showErrorAlert("Database Error", "Failed to save re-evaluated patient record.");
                }
            });

            saveTask.setOnFailed(ev -> {
                showErrorAlert("Connection Failure", "SQL Server re-evaluation update failed: " + saveTask.getException().getMessage());
            });

            new Thread(saveTask).start();
        });
    }

    private void startEscalationTimer() {
        escalationTimeline = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(
                javafx.util.Duration.seconds(10),
                event -> runEscalationCycle()
            )
        );
        escalationTimeline.setCycleCount(javafx.animation.Timeline.INDEFINITE);
        escalationTimeline.play();
    }

    public void stopTimer() {
        if (escalationTimeline != null) {
            escalationTimeline.stop();
        }
    }

    private void runEscalationCycle() {
        if (heap == null || heap.isEmpty()) {
            view.renderAlerts(new java.util.ArrayList<>());
            return;
        }

        List<Patient> patients = heap.getRawHeap();
        boolean changed = false;
        long now = System.currentTimeMillis();
        com.service.PatientService service = new com.service.PatientService();
        java.util.List<String> alerts = new java.util.ArrayList<>();

        for (Patient p : patients) {
            long elapsedMinutes = (now - p.getRegisteredAt().getTime()) / (60 * 1000);

            int newWaitScore = service.calculateWaitingTimeScore(elapsedMinutes);
            if (newWaitScore != p.getWaitingTimeScore()) {
                p.setWaitingTimeScore(newWaitScore);
                int oldPriority = p.getPriorityScore();
                int newPriority = p.getSeverityScore() + p.getVitalInstabilityScore() + p.getAgeRiskScore() + newWaitScore;
                p.setPriorityScore(newPriority);

                try {
                    patientDAO.updatePatientEscalation(p.getPatientId(), newPriority, newWaitScore);
                } catch (SQLException e) {
                    System.err.println("Escalation DB save failed: " + e.getMessage());
                }

                heap.updatePriority(p.getPatientId(), newPriority);
                changed = true;
            }

            if (elapsedMinutes >= 45) {
                alerts.add("LONG WAIT ALERT\n" + p.getFullName() + " (Wait: " + elapsedMinutes + "m)\nPriority: " + p.getPriorityScore() + " (Escalation: +" + p.getWaitingTimeScore() + ")");
            }

            if (p.getEmergencySeverity().equalsIgnoreCase("Critical")) {
                alerts.add("CRITICAL PATIENT WAITING\n" + p.getFullName() + "\nPriority Score: " + p.getPriorityScore() + "\nType: " + p.getEmergencyType());
            }
        }

        if (changed) {
            renderView();
        }

        view.renderAlerts(alerts);
    }

    /**
     * Navigates back to the Dashboard command center.
     */
    private void handleBack() {
        MainApp.getInstance().showDashboardScreen(loggedInStaff);
    }

    /**
     * Logs out the user and shows the Login screen.
     */
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to log out of the clinical queue console?", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Queue Console - Logout");
        alert.setHeaderText(null);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                MainApp.getInstance().showLoginScreen();
            }
        });
    }

    /**
     * Textual tree-mapping visualization of the binary Max-Heap structure inside the internal array.
     */
    private String formatHeapArray(MaxHeap heap) {
        if (heap == null || heap.isEmpty()) {
            return "No active patients in queue. Max-Heap is empty.";
        }

        StringBuilder sb = new StringBuilder();
        List<Patient> raw = heap.getRawHeap();
        sb.append("Array Index Mapping (Visual Binary Tree Node Indexing):\n\n");

        for (int i = 0; i < raw.size(); i++) {
            Patient p = raw.get(i);
            sb.append(String.format("[%d] %s (Score: %d, Acuity: %s)\n", 
                i, p.getFullName(), p.getPriorityScore(), p.getEmergencySeverity()));

            if (i > 0) {
                int parentIdx = (i - 1) / 2;
                sb.append(String.format("   ├── Parent: [%d] (%s)\n", parentIdx, raw.get(parentIdx).getFullName()));
            } else {
                sb.append("   ├── Parent: None [ROOT NODE]\n");
            }

            int leftChildIdx = 2 * i + 1;
            int rightChildIdx = 2 * i + 2;

            if (leftChildIdx < raw.size()) {
                sb.append(String.format("   ├── Left Child: [%d] (%s)\n", leftChildIdx, raw.get(leftChildIdx).getFullName()));
            }
            if (rightChildIdx < raw.size()) {
                sb.append(String.format("   └── Right Child: [%d] (%s)\n", rightChildIdx, raw.get(rightChildIdx).getFullName()));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
