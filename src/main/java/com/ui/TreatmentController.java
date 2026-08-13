package com.ui;

import com.dao.DoctorDAO;
import com.dao.DoctorDAOImpl;
import com.dao.PatientDAO;
import com.dao.PatientDAOImpl;
import com.dao.TreatmentDAO;
import com.dao.TreatmentDAOImpl;
import com.model.Doctor;
import com.model.Patient;
import com.model.Staff;
import com.model.Treatment;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Controller class coordinating Consultation & Treatment operations.
 */
public class TreatmentController {

    private final TreatmentView view;
    private final Staff loggedInStaff;
    private final Patient patient;

    private final DoctorDAO doctorDAO;
    private final TreatmentDAO treatmentDAO;
    private final PatientDAO patientDAO;

    private Treatment activeTreatment;
    private Timestamp sessionStartTime;

    public TreatmentController(TreatmentView view, Staff loggedInStaff) {
        this.view = view;
        this.loggedInStaff = loggedInStaff;
        this.patient = view.getPatient();

        this.doctorDAO = new DoctorDAOImpl();
        this.treatmentDAO = new TreatmentDAOImpl();
        this.patientDAO = new PatientDAOImpl();

        this.sessionStartTime = new Timestamp(System.currentTimeMillis());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        view.getLblStartTime().setText("Session Start Time: " + sdf.format(sessionStartTime));

        initEventHandlers();
        loadDoctors();
        checkActiveTreatment();
    }

    private void initEventHandlers() {
        view.getBtnSaveNotes().setOnAction(e -> handleSaveDraft());
        view.getBtnCompleteTreatment().setOnAction(e -> handleCompleteTreatment());

        // ComboBox change listener
        view.getCbAssignDoctor().getSelectionModel().selectedItemProperty().addListener((obs, oldDoc, newDoc) -> {
            if (newDoc != null) {
                view.getLblDocSpecialization().setText("Specialization: " + newDoc.getSpecialization());
                view.getLblDocAvailability().setText("Status: " + newDoc.getAvailability());
            } else {
                view.getLblDocSpecialization().setText("Specialization: --");
                view.getLblDocAvailability().setText("Status: --");
            }
        });
    }

    /**
     * Checks if there's already an active treatment session recorded for this patient in the DB.
     */
    private void checkActiveTreatment() {
        Task<Treatment> checkTask = new Task<>() {
            @Override
            protected Treatment call() throws SQLException {
                return treatmentDAO.getActiveTreatmentByPatientId(patient.getPatientId());
            }
        };

        checkTask.setOnSucceeded(e -> {
            activeTreatment = checkTask.getValue();
            if (activeTreatment != null) {
                view.getTxtNotes().setText(activeTreatment.getTreatmentNotes());
                sessionStartTime = activeTreatment.getStartTime();
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                view.getLblStartTime().setText("Session Start Time: " + sdf.format(sessionStartTime));
                
                // Try to pre-select the assigned doctor in the combobox
                for (Doctor doc : view.getDoctorsList()) {
                    if (doc.getDoctorId() == activeTreatment.getDoctorId()) {
                        view.getCbAssignDoctor().setValue(doc);
                        break;
                    }
                }
            }
        });

        new Thread(checkTask).start();
    }

    /**
     * Loads available doctors from SQL Server.
     */
    private void loadDoctors() {
        Task<List<Doctor>> loadTask = new Task<>() {
            @Override
            protected List<Doctor> call() throws SQLException {
                return doctorDAO.getAvailableDoctors();
            }
        };

        loadTask.setOnSucceeded(e -> {
            view.getDoctorsList().setAll(loadTask.getValue());
            // Re-check selection mapping once doctors load
            if (activeTreatment != null) {
                for (Doctor doc : view.getDoctorsList()) {
                    if (doc.getDoctorId() == activeTreatment.getDoctorId()) {
                        view.getCbAssignDoctor().setValue(doc);
                        break;
                    }
                }
            }
        });

        new Thread(loadTask).start();
    }

    /**
     * Saves notes as draft and marks assigned doctor as busy in database.
     */
    private void handleSaveDraft() {
        Doctor selectedDoc = view.getCbAssignDoctor().getValue();
        if (selectedDoc == null) {
            showErrorAlert("Validation Failed", "Please select a physician to assign to this patient.");
            return;
        }

        String notes = view.getTxtNotes().getText();

        Task<Boolean> saveTask = new Task<>() {
            @Override
            protected Boolean call() throws SQLException {
                if (activeTreatment == null) {
                    // Create new active treatment
                    activeTreatment = new Treatment();
                    activeTreatment.setPatientId(patient.getPatientId());
                    activeTreatment.setDoctorId(selectedDoc.getDoctorId());
                    activeTreatment.setTreatmentNotes(notes);
                    activeTreatment.setStartTime(sessionStartTime);
                    activeTreatment.setTreatmentStatus("In Treatment");

                    boolean success = treatmentDAO.insertTreatment(activeTreatment);
                    if (success) {
                        doctorDAO.updateDoctorAvailability(selectedDoc.getDoctorId(), "Busy");
                    }
                    return success;
                } else {
                    // Update notes for existing active treatment
                    return treatmentDAO.completeTreatment(patient.getPatientId(), notes, null); // Notes draft update
                }
            }
        };

        saveTask.setOnSucceeded(e -> {
            if (saveTask.getValue()) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Draft treatment notes saved successfully.");
                alert.setTitle("Triage Room - Draft Saved");
                alert.setHeaderText(null);
                alert.showAndWait();
            } else {
                showErrorAlert("Database Error", "Failed to save draft notes.");
            }
        });

        saveTask.setOnFailed(e -> {
            showErrorAlert("Connection Failure", "SQL Server draft save failed: " + saveTask.getException().getMessage());
        });

        new Thread(saveTask).start();
    }

    /**
     * Validates notes, sets status to completed, records end time, sets doctor availability to Available,
     * updates SQL Server, and redirects to Dashboard.
     */
    private void handleCompleteTreatment() {
        Doctor selectedDoc = view.getCbAssignDoctor().getValue();
        if (selectedDoc == null) {
            showErrorAlert("Validation Failed", "Please select a physician to complete treatment.");
            return;
        }

        String notes = view.getTxtNotes().getText().trim();
        if (notes.isEmpty()) {
            showErrorAlert("Validation Failed", "Treatment completion requires clinical notes.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, 
            "Mark triage session for patient \"" + patient.getFullName() + "\" as completed?\n" +
            "Physician: " + selectedDoc.getFullName() + "\n" +
            "This will discharge them from the active queue.",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Complete Treatment Session");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                Task<Boolean> completeTask = new Task<>() {
                    @Override
                    protected Boolean call() throws SQLException {
                        Timestamp now = new Timestamp(System.currentTimeMillis());
                        
                        // 1. Insert or update the Treatment row
                        if (activeTreatment == null) {
                            activeTreatment = new Treatment();
                            activeTreatment.setPatientId(patient.getPatientId());
                            activeTreatment.setDoctorId(selectedDoc.getDoctorId());
                            activeTreatment.setTreatmentNotes(notes);
                            activeTreatment.setStartTime(sessionStartTime);
                            activeTreatment.setEndTime(now);
                            activeTreatment.setTreatmentStatus("Completed");
                            treatmentDAO.insertTreatment(activeTreatment);
                        } else {
                            // Update existing
                            treatmentDAO.completeTreatment(patient.getPatientId(), notes, now);
                        }

                        // 2. Set patient status to Completed and CompletedAt in Patient table
                        patientDAO.updatePatientStatus(patient.getPatientId(), "Completed", now);

                        // 3. Reset doctor availability to 'Available'
                        doctorDAO.updateDoctorAvailability(selectedDoc.getDoctorId(), "Available");

                        return true;
                    }
                };

                completeTask.setOnSucceeded(e -> {
                    Alert success = new Alert(Alert.AlertType.INFORMATION, "Treatment completed successfully.\nPatient is discharged.");
                    success.setTitle("Treatment Completed");
                    success.setHeaderText(null);
                    success.showAndWait();

                    // Switch back to Emergency Queue
                    MainApp.getInstance().showEmergencyQueueScreen(loggedInStaff);
                });

                completeTask.setOnFailed(e -> {
                    showErrorAlert("Database Failure", "Unable to complete treatment.\nDetails: " + completeTask.getException().getMessage());
                });

                new Thread(completeTask).start();
            }
        });
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
