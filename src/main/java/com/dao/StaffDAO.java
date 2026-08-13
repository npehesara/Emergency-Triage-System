package com.dao;

import com.model.Staff;
import java.sql.SQLException;

/**
 * Data Access Object interface for Staff database operations.
 */
public interface StaffDAO {
    
    /**
     * Authenticates a staff member.
     * Checks if a staff member exists with the given username, is active,
     * and their stored password matches the provided password.
     *
     * @param username The username input by the user
     * @param password The plaintext password input by the user
     * @return Staff object if authenticated successfully, null otherwise
     * @throws SQLException If database access error occurs
     */
    Staff authenticate(String username, String password) throws SQLException;
}
