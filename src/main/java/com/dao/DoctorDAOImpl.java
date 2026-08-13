package com.dao;

import com.database.DatabaseConnection;
import com.model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of DoctorDAO.
 */
public class DoctorDAOImpl implements DoctorDAO {

    @Override
    public List<Doctor> getAllDoctors() throws SQLException {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM Doctor";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Doctor(
                        rs.getInt("DoctorID"),
                        rs.getString("FullName"),
                        rs.getString("Specialization"),
                        rs.getString("Availability")
                ));
            }
        }
        return list;
    }

    @Override
    public List<Doctor> getAvailableDoctors() throws SQLException {
        List<Doctor> list = new ArrayList<>();
        String sql = "SELECT * FROM Doctor WHERE Availability = 'Available'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(new Doctor(
                        rs.getInt("DoctorID"),
                        rs.getString("FullName"),
                        rs.getString("Specialization"),
                        rs.getString("Availability")
                ));
            }
        }
        return list;
    }

    @Override
    public boolean updateDoctorAvailability(int doctorId, String availability) throws SQLException {
        String sql = "UPDATE Doctor SET Availability = ? WHERE DoctorID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, availability);
            stmt.setInt(2, doctorId);
            return stmt.executeUpdate() > 0;
        }
    }
}
