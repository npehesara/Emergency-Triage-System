package com.dao;

import com.model.Treatment;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Data Access Object interface for Patient Treatment operations.
 */
public interface TreatmentDAO {

    /**
     * Records a new treatment session (starts doctor assignment).
     */
    boolean insertTreatment(Treatment treatment) throws SQLException;

    /**
     * Marks a treatment session as completed, recording notes and end time.
     */
    boolean completeTreatment(int patientId, String notes, Timestamp endTime) throws SQLException;

    /**
     * Retrieves the active treatment for a patient (Status = 'In Treatment').
     */
    Treatment getActiveTreatmentByPatientId(int patientId) throws SQLException;
}
