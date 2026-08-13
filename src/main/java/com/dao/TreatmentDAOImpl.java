package com.dao;

import com.database.DatabaseConnection;
import com.model.Treatment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;

/**
 * JDBC implementation of TreatmentDAO.
 */
public class TreatmentDAOImpl implements TreatmentDAO {

    @Override
    public boolean insertTreatment(Treatment treatment) throws SQLException {
        String sql = "INSERT INTO Treatment (PatientID, StaffID, TreatmentNotes, TreatmentStartTime, TreatmentEndTime, TreatmentResult) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, treatment.getPatientId());
            stmt.setInt(2, treatment.getDoctorId());
            stmt.setString(3, treatment.getTreatmentNotes());
            stmt.setTimestamp(4, treatment.getStartTime());
            if (treatment.getEndTime() != null) {
                stmt.setTimestamp(5, treatment.getEndTime());
            } else {
                stmt.setNull(5, Types.TIMESTAMP);
            }
            stmt.setString(6, treatment.getTreatmentStatus());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean completeTreatment(int patientId, String notes, Timestamp endTime) throws SQLException {
        String sql = "UPDATE Treatment SET TreatmentNotes = ?, TreatmentEndTime = ?, TreatmentResult = 'Completed' " +
                     "WHERE PatientID = ? AND TreatmentResult = 'In Treatment'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, notes);
            stmt.setTimestamp(2, endTime);
            stmt.setInt(3, patientId);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public Treatment getActiveTreatmentByPatientId(int patientId) throws SQLException {
        String sql = "SELECT * FROM Treatment WHERE PatientID = ? AND TreatmentResult = 'In Treatment'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Treatment t = new Treatment();
                    t.setTreatmentId(rs.getInt("TreatmentID"));
                    t.setPatientId(rs.getInt("PatientID"));
                    t.setDoctorId(rs.getInt("StaffID"));
                    t.setTreatmentNotes(rs.getString("TreatmentNotes"));
                    t.setStartTime(rs.getTimestamp("TreatmentStartTime"));
                    t.setEndTime(rs.getTimestamp("TreatmentEndTime"));
                    t.setTreatmentStatus(rs.getString("TreatmentResult"));
                    return t;
                }
            }
        }
        return null;
    }
}
