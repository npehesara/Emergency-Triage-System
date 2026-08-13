package com.ui;

import com.model.Patient;
import com.model.Staff;
import com.service.PatientService;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.sql.SQLException;

/**
 * Controller class managing the user actions for Patient Registration and Live Preview.
 */
public class PatientRegistrationController {

    private final PatientRegistrationView view;
    private final Staff loggedInStaff;
    private final PatientService patientService;

    public PatientRegistrationController(PatientRegistrationView view, Staff loggedInStaff) {
        this.view = view;
        this.loggedInStaff = loggedInStaff;
        this.patientService = new PatientService();

        initEventHandlers();
        initLivePreviewListeners();
        updateLivePreview(); // Run initial live preview rendering
    }

    /**
     * Binds click events to control buttons.
     */
    private void initEventHandlers() {
        view.getRegisterButton().setOnAction(e -> handleRegister());
        view.getClearButton().setOnAction(e -> handleClear());
        view.getLogoutButton().setOnAction(e -> handleLogout());
        view.getBackButton().setOnAction(e -> handleBack());
    }

    private void handleBack() {
        MainApp.getInstance().showDashboardScreen(loggedInStaff);
    }

    /**
     * Binds text and value listeners to form components to trigger real-time priority updates.
     */
    private void initLivePreviewListeners() {
        // Recalculates preview on every key stroke or item change
        view.getTxtAge().textProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
        view.getCbSeverity().valueProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
        
        view.getTxtHeartRate().textProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
        view.getTxtSpO2().textProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
        view.getTxtSystolicBP().textProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
        view.getTxtDiastolicBP().textProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
        view.getTxtTemperature().textProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
        view.getTxtRespiratoryRate().textProperty().addListener((obs, oldVal, newVal) -> updateLivePreview());
    }

    /**
     * Reads fields from the UI, falls back to safe baseline clinical defaults
     * for empty/invalid fields, and triggers the live scoring panel update.
     */
    private void updateLivePreview() {
        // Read form inputs, fall back to normal physiological values if empty/malformed
        int age = parseIntegerOrDefault(view.getAgeString(), 30);
        String severity = view.getEmergencySeverity();
        if (severity == null || severity.isEmpty()) {
            severity = "Low";
        }
        
        int hr = parseIntegerOrDefault(view.getHeartRateString(), 75);
        int spo2 = parseIntegerOrDefault(view.getSpO2String(), 98);
        int sbp = parseIntegerOrDefault(view.getSystolicBPString(), 120);
        int dbp = parseIntegerOrDefault(view.getDiastolicBPString(), 80);
        double temp = parseDoubleOrDefault(view.getTemperatureString(), 36.8);
        int rr = parseIntegerOrDefault(view.getRespiratoryRateString(), 16);

        // Perform sub-calculations via service
        int severityScore = patientService.calculateSeverityScore(severity);
        int ageScore = patientService.calculateAgeRiskScore(age);
        int vitalScore = patientService.calculateVitalInstabilityScore(hr, spo2, sbp, dbp, temp, rr);
        int totalScore = severityScore + ageScore + vitalScore;

        // Render the calculated live details on the Priority Preview card
        view.updatePreview(totalScore, severity, severityScore, vitalScore, ageScore);
    }

    /**
     * Performs form validation and asynchronous database save operation.
     */
    private void handleRegister() {
        view.clearErrorMessages();

        String fullName = view.getFullName();
        String ageStr = view.getAgeString();
        String gender = view.getGender();
        String phone = view.getPhone();
        String emergencyType = view.getEmergencyType();
        String severity = view.getEmergencySeverity();
        
        String hrStr = view.getHeartRateString();
        String spo2Str = view.getSpO2String();
        String sbpStr = view.getSystolicBPString();
        String dbpStr = view.getDiastolicBPString();
        String tempStr = view.getTemperatureString();
        String rrStr = view.getRespiratoryRateString();

        boolean isValid = true;

        // 1. Patient Demographics Validation
        if (fullName.isEmpty()) {
            view.setErrorName("Full Name is required.");
            isValid = false;
        }

        int age = -1;
        if (ageStr.isEmpty()) {
            view.setErrorAge("Age is required.");
            isValid = false;
        } else {
            try {
                age = Integer.parseInt(ageStr);
                if (age < 0 || age > 120) {
                    view.setErrorAge("Age must be between 0 and 120.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                view.setErrorAge("Age must be a valid number.");
                isValid = false;
            }
        }

        if (gender == null || gender.isEmpty()) {
            view.setErrorGender("Gender is required.");
            isValid = false;
        }

        if (phone.isEmpty()) {
            view.setErrorPhone("Phone number is required.");
            isValid = false;
        }

        // 2. Emergency Information Validation
        if (emergencyType.isEmpty()) {
            view.setErrorType("Emergency complaint / symptoms required.");
            isValid = false;
        }

        if (severity == null || severity.isEmpty()) {
            view.setErrorSeverity("Clinical severity scale required.");
            isValid = false;
        }

        // 3. Vital Signs Validation
        int hr = -1;
        if (hrStr.isEmpty()) {
            view.setErrorHeartRate("Required.");
            isValid = false;
        } else {
            try {
                hr = Integer.parseInt(hrStr);
                if (hr < 20 || hr > 300) {
                    view.setErrorHeartRate("Must be 20-300 BPM.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                view.setErrorHeartRate("Must be numeric.");
                isValid = false;
            }
        }

        int spo2 = -1;
        if (spo2Str.isEmpty()) {
            view.setErrorSpO2("Required.");
            isValid = false;
        } else {
            try {
                spo2 = Integer.parseInt(spo2Str);
                if (spo2 < 0 || spo2 > 100) {
                    view.setErrorSpO2("Must be 0-100.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                view.setErrorSpO2("Must be numeric.");
                isValid = false;
            }
        }

        int sbp = -1;
        int dbp = -1;
        if (sbpStr.isEmpty() || dbpStr.isEmpty()) {
            view.setErrorBP("Both Systolic and Diastolic are required.");
            isValid = false;
        } else {
            try {
                sbp = Integer.parseInt(sbpStr);
                dbp = Integer.parseInt(dbpStr);
                if (sbp < 50 || sbp > 300 || dbp < 30 || dbp > 200) {
                    view.setErrorBP("Systolic: 50-300, Diastolic: 30-200 mmHg.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                view.setErrorBP("Must be numeric.");
                isValid = false;
            }
        }

        double temp = -1;
        if (tempStr.isEmpty()) {
            view.setErrorTemp("Required.");
            isValid = false;
        } else {
            try {
                temp = Double.parseDouble(tempStr);
                if (temp < 25.0 || temp > 45.0) {
                    view.setErrorTemp("Must be 25.0 - 45.0°C.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                view.setErrorTemp("Must be numeric.");
                isValid = false;
            }
        }

        int rr = -1;
        if (rrStr.isEmpty()) {
            view.setErrorRespRate("Required.");
            isValid = false;
        } else {
            try {
                rr = Integer.parseInt(rrStr);
                if (rr < 4 || rr > 80) {
                    view.setErrorRespRate("Must be 4-80 breaths/min.");
                    isValid = false;
                }
            } catch (NumberFormatException e) {
                view.setErrorRespRate("Must be numeric.");
                isValid = false;
            }
        }

        if (!isValid) {
            return; // Abort registration if client validation errors exist
        }

        // Fields are valid! Construct Patient Object
        Patient patient = new Patient();
        patient.setFullName(fullName);
        patient.setAge(age);
        patient.setGender(gender);
        patient.setPhone(phone);
        patient.setEmergencyType(emergencyType);
        patient.setEmergencySeverity(severity);
        
        patient.setHeartRate(hr);
        patient.setSpO2(spo2);
        patient.setSystolicBP(sbp);
        patient.setDiastolicBP(dbp);
        patient.setTemperature(temp);
        patient.setRespiratoryRate(rr);
        
        patient.setRegisteredBy(loggedInStaff.getStaffId());

        // Disable UI action button during SQL insert
        view.getRegisterButton().setDisable(true);

        // Run SQL Server insertion asynchronously to keep UI responsive
        Task<Boolean> saveTask = new Task<>() {
            @Override
            protected Boolean call() throws SQLException {
                return patientService.registerPatient(patient);
            }
        };

        saveTask.setOnSucceeded(event -> {
            view.getRegisterButton().setDisable(false);
            boolean success = saveTask.getValue();
            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Registration Successful");
                alert.setHeaderText(null);
                alert.setContentText("Patient record saved successfully!\n" +
                        "Name: " + patient.getFullName() + "\n" +
                        "Severity: " + patient.getEmergencySeverity() + "\n" +
                        "Priority Score: " + patient.getPriorityScore() + "\n" +
                        "Triage Status: " + patient.getStatus());
                alert.showAndWait();

                // Reset forms and preview
                view.clearFields();
                updateLivePreview();

                // Navigate back to Triage Dashboard
                MainApp.getInstance().showDashboardScreen(loggedInStaff);
            } else {
                showErrorAlert("Database Failure", "The database failed to record the patient file. Please try again.");
            }
        });

        saveTask.setOnFailed(event -> {
            view.getRegisterButton().setDisable(false);
            Throwable err = saveTask.getException();
            String msg = err.getMessage();
            if (msg != null && msg.contains("CHECK constraint")) {
                showErrorAlert("Validation Error",
                    "One or more vital sign values are outside the allowed clinical range.\n" +
                    "Please review Heart Rate, SpO2, Blood Pressure, Temperature, and Respiratory Rate.\n\n" +
                    "Technical: " + msg);
            } else {
                showErrorAlert("Database Connection Error", "Unable to insert patient record.\nDetails: " + msg);
            }
            err.printStackTrace();
        });

        new Thread(saveTask).start();
    }

    /**
     * Clears form inputs and triggers a preview reset.
     */
    private void handleClear() {
        view.clearFields();
        updateLivePreview();
    }

    /**
     * Confirms and logs out operator.
     */
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to log out of the triage intake console?", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Triage Console - Logout");
        alert.setHeaderText(null);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                MainApp.getInstance().showLoginScreen();
            }
        });
    }

    // Helper utilities for default parsing to keep live calculations clean
    private int parseIntegerOrDefault(String text, int defaultValue) {
        if (text == null || text.trim().isEmpty()) return defaultValue;
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private double parseDoubleOrDefault(String text, double defaultValue) {
        if (text == null || text.trim().isEmpty()) return defaultValue;
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
