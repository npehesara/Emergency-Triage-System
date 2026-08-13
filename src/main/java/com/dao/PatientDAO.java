package com.dao;

import com.model.Patient;
import java.sql.SQLException;

/**
 * Data Access Object interface for Patient operations.
 */
public interface PatientDAO {

    /**
     * Inserts a new patient record into the SQL Server database.
     *
     * @param patient The Patient model containing patient data and scores
     * @return true if successful, false otherwise
     * @throws SQLException If database insertion fails
     */
    boolean insertPatient(Patient patient) throws SQLException;

    /**
     * Retrieves all patients currently waiting in the emergency queue.
     * Status must be 'Waiting'.
     *
     * @return List of waiting Patient objects
     * @throws SQLException If database retrieval fails
     */
    java.util.List<Patient> getWaitingPatients() throws SQLException;

    /**
     * Updates the status of a patient in the database.
     * Used when calling a patient into treatment or completing treatment.
     *
     * @param patientId ID of the patient
     * @param newStatus New status value ('Waiting', 'In Treatment', 'Completed')
     * @param completedAt Timestamp for treatment completion (or null)
     * @return true if successful, false otherwise
     * @throws SQLException If database update fails
     */
    boolean updatePatientStatus(int patientId, String newStatus, java.sql.Timestamp completedAt) throws SQLException;

    /**
     * Overrides/updates a patient's priority score.
     *
     * @param patientId ID of the patient
     * @param newScore The new calculated or overridden Priority Score
     * @param updateTime Timestamp when the priority change occurred
     * @return true if successful, false otherwise
     * @throws SQLException If database update fails
     */
    boolean updatePatientPriority(int patientId, int newScore, java.sql.Timestamp updateTime) throws SQLException;

    /**
     * Searches patients in database by Name/ID and filters by status/severity.
     */
    java.util.List<Patient> searchPatients(String searchVal, String statusFilter, String severityFilter) throws SQLException;

    /**
     * Retrieves patients registered in a specific timeframe, joined with Doctor/Treatment info.
     */
    java.util.List<Patient> getReportPatients(java.sql.Timestamp from, java.sql.Timestamp to) throws SQLException;

    /**
     * Retrieves aggregated ReportsStats DTO for a specific timeframe.
     */
    com.model.ReportsStats getReportsStats(java.sql.Timestamp from, java.sql.Timestamp to) throws SQLException;

    /**
     * Updates vital signs, severity, and recalculated scores for priority re-evaluation.
     */
    boolean reEvaluatePatient(Patient patient) throws SQLException;

    /**
     * Updates patient priority score and waiting time escalation score.
     */
    boolean updatePatientEscalation(int patientId, int priorityScore, int waitTimeScore) throws SQLException;
}
