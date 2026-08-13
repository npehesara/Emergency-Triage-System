package com.dao;

import com.model.Doctor;
import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for Doctor operations.
 */
public interface DoctorDAO {
    
    /**
     * Retrieves all doctors recorded in the database.
     */
    List<Doctor> getAllDoctors() throws SQLException;
    
    /**
     * Retrieves doctors whose availability status is 'Available'.
     */
    List<Doctor> getAvailableDoctors() throws SQLException;
    
    /**
     * Updates doctor availability status (e.g. 'Available', 'Busy').
     */
    boolean updateDoctorAvailability(int doctorId, String availability) throws SQLException;
}
