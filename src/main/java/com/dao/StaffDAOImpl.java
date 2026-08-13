package com.dao;

import com.database.DatabaseConnection;
import com.model.Staff;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Implementation of StaffDAO using JDBC to interact with Microsoft SQL Server.
 */
public class StaffDAOImpl implements StaffDAO {

    @Override
    public Staff authenticate(String username, String password) throws SQLException {
        // Query to fetch active staff members. StaffID, FullName, PasswordHash, etc.
        // Using parameterized PreparedStatement to prevent SQL Injection.
        String sql = "SELECT StaffID, FullName, Username, PasswordHash, Role, CreatedAt, IsActive " +
                     "FROM Staff " +
                     "WHERE Username = ? AND IsActive = 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Set the username parameter
            stmt.setString(1, username);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("PasswordHash");

                    // For the university prototype, we compare the passwords directly in Java.
                    // Stored password hash field holds the plaintext login password for now.
                    if (storedPassword != null && storedPassword.equals(password)) {
                        Staff staff = new Staff();
                        staff.setStaffId(rs.getInt("StaffID"));
                        staff.setFullName(rs.getString("FullName"));
                        staff.setUsername(rs.getString("Username"));
                        staff.setPasswordHash(storedPassword);
                        staff.setRole(rs.getString("Role"));
                        staff.setCreatedAt(rs.getTimestamp("CreatedAt"));
                        staff.setActive(rs.getBoolean("IsActive"));
                        return staff;
                    }
                }
            }
        }
        // Returns null if credentials don't match, user doesn't exist, or user is inactive
        return null;
    }
}
