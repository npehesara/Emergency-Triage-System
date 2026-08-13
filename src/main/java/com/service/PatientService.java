package com.service;

import com.dao.PatientDAO;
import com.dao.PatientDAOImpl;
import com.model.Patient;

import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Service class orchestrating clinical priority score calculations and Patient business logic.
 */
public class PatientService {

    private final PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAOImpl();
    }

    /**
     * Calculates the patient's priority scores (Severity, Age Risk, and Vital Instability)
     * and sets them on the Patient model.
     *
     * @param patient The Patient model to score
     */
    public void calculateAndSetScores(Patient patient) {
        int severityScore = calculateSeverityScore(patient.getEmergencySeverity());
        int ageRiskScore = calculateAgeRiskScore(patient.getAge());
        int vitalScore = calculateVitalInstabilityScore(
                patient.getHeartRate(),
                patient.getSpO2(),
                patient.getSystolicBP(),
                patient.getDiastolicBP(),
                patient.getTemperature(),
                patient.getRespiratoryRate()
        );

        patient.setSeverityScore(severityScore);
        patient.setAgeRiskScore(ageRiskScore);
        patient.setVitalInstabilityScore(vitalScore);
        patient.setWaitingTimeScore(0);
        
        // Priority Score is the sum of all clinical sub-scores
        int totalPriority = severityScore + ageRiskScore + vitalScore;
        patient.setPriorityScore(totalPriority);
    }

    /**
     * Maps Emergency Severity options to numerical priority scores.
     */
    public int calculateSeverityScore(String severity) {
        if (severity == null) return 0;
        switch (severity.trim()) {
            case "Critical": return 50;
            case "Urgent": return 35;
            case "Moderate": return 20;
            case "Low": return 10;
            default: return 0;
        }
    }

    /**
     * Calculates risk score based on patient age brackets.
     */
    public int calculateAgeRiskScore(int age) {
        if (age < 0) return 0;
        if (age < 2 || age > 75) {
            return 15; // High-risk brackets (Infants/Elderly)
        } else if ((age >= 2 && age <= 12) || (age >= 60 && age <= 75)) {
            return 10; // Medium-risk brackets (Children/Older Adults)
        }
        return 0;      // Standard age risk
    }

    /**
     * Calculates clinical vital sign instability.
     * Computes points for vitals falling outside defined medical baseline norms.
     */
    public int calculateVitalInstabilityScore(int hr, int spo2, int sbp, int dbp, double temp, int rr) {
        int score = 0;

        // 1. SpO2 (%) - Normal >= 95
        if (spo2 < 90) {
            score += 25; // Severe hypoxia
        } else if (spo2 >= 90 && spo2 <= 94) {
            score += 10; // Mild hypoxia
        }

        // 2. Heart Rate (BPM) - Normal 60 - 100
        if (hr < 50 || hr > 120) {
            score += 20; // Severe bradycardia/tachycardia
        } else if ((hr >= 50 && hr <= 59) || (hr >= 101 && hr <= 120)) {
            score += 10; // Borderline
        }

        // 3. Systolic Blood Pressure (mmHg) - Normal 90 - 120
        if (sbp < 80 || sbp > 160) {
            score += 20; // Severe hypotension / hypertensive crisis
        } else if ((sbp >= 80 && sbp <= 89) || (sbp >= 121 && sbp <= 159)) {
            score += 10; // Abnormal
        }

        // 4. Diastolic Blood Pressure (mmHg) - Normal 60 - 80
        if (dbp < 50 || dbp > 100) {
            score += 10; // Severe
        } else if ((dbp >= 50 && dbp <= 59) || (dbp >= 81 && dbp <= 100)) {
            score += 5;  // Abnormal
        }

        // 5. Temperature (°C) - Normal 36.5 - 37.5
        if (temp < 35.0 || temp > 39.0) {
            score += 20; // Severe Hypothermia / Hyperpyrexia
        } else if ((temp >= 35.0 && temp <= 36.4) || (temp >= 37.6 && temp <= 38.9)) {
            score += 10; // Hypothermia / Fever
        }

        // 6. Respiratory Rate (breaths/min) - Normal 12 - 20
        if (rr < 10 || rr > 30) {
            score += 20; // Severe respiratory depression / tachypnea
        } else if ((rr >= 10 && rr <= 11) || (rr >= 21 && rr <= 30)) {
            score += 10; // Abnormal
        }

        return score;
    }

    /**
     * Executes Patient business validation, calculates final scores,
     * assigns system timestamps, and calls the database insert.
     *
     * @param patient Patient record to register
     * @return true if insertion succeeds
     * @throws SQLException If database access fails
     */
    public boolean registerPatient(Patient patient) throws SQLException {
        // Enforce calculations
        calculateAndSetScores(patient);
        
        // Default system fields on registration
        patient.setStatus("Waiting");
        patient.setWaitingTimeScore(0);
        
        Timestamp now = new Timestamp(System.currentTimeMillis());
        patient.setRegisteredAt(now);
        patient.setLastPriorityUpdate(now);
        patient.setCompletedAt(null);

        return patientDAO.insertPatient(patient);
    }

    /**
     * Calculates escalation score based on elapsed waiting time in minutes.
     * Configurable scoring rules:
     * - 0 to 10 mins: +0
     * - 10 to 20 mins: +5
     * - 20 to 30 mins: +10
     * - 30 to 45 mins: +15
     * - 45+ mins: +20
     */
    public int calculateWaitingTimeScore(long elapsedMinutes) {
        if (elapsedMinutes < 10) return 0;
        if (elapsedMinutes < 20) return 5;
        if (elapsedMinutes < 30) return 10;
        if (elapsedMinutes < 45) return 15;
        return 20;
    }

    /**
     * Recalculates the priority score of a patient by computing clinical scores
     * and adding waiting time escalation.
     */
    public void recalculatePriorityWithEscalation(Patient patient, long elapsedMinutes) {
        int severityScore = calculateSeverityScore(patient.getEmergencySeverity());
        int ageRiskScore = calculateAgeRiskScore(patient.getAge());
        int vitalScore = calculateVitalInstabilityScore(
                patient.getHeartRate(),
                patient.getSpO2(),
                patient.getSystolicBP(),
                patient.getDiastolicBP(),
                patient.getTemperature(),
                patient.getRespiratoryRate()
        );
        int waitTimeScore = calculateWaitingTimeScore(elapsedMinutes);

        patient.setSeverityScore(severityScore);
        patient.setAgeRiskScore(ageRiskScore);
        patient.setVitalInstabilityScore(vitalScore);
        patient.setWaitingTimeScore(waitTimeScore);

        int totalPriority = severityScore + ageRiskScore + vitalScore + waitTimeScore;
        patient.setPriorityScore(totalPriority);
    }
}
