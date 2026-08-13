package com.dao;

import com.database.DatabaseConnection;
import com.model.DashboardStats;
import com.model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of DashboardDAO for SQL Server.
 */
public class DashboardDAOImpl implements DashboardDAO {

    @Override
    public DashboardStats getStats() throws SQLException {
        DashboardStats stats = new DashboardStats();

        // Optimized query to fetch all statistics and the last registered patient in a single database trip
        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'Waiting') AS TotalWaiting, " +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'In Treatment') AS InTreatment, " +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'Completed' AND CAST(CompletedAt AS DATE) = CAST(GETDATE() AS DATE)) AS CompletedToday, " +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'Waiting' AND EmergencySeverity = 'Critical') AS CriticalWaiting, " +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'Waiting' AND EmergencySeverity = 'Urgent') AS UrgentCount, " +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'Waiting' AND EmergencySeverity = 'Moderate') AS ModerateCount, " +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'Waiting' AND EmergencySeverity = 'Low') AS LowCount, " +
                "(SELECT TOP 1 FullName FROM Patient ORDER BY RegisteredAt DESC) AS LastPatientName";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                stats.setTotalWaiting(rs.getInt("TotalWaiting"));
                stats.setInTreatment(rs.getInt("InTreatment"));
                stats.setCompletedToday(rs.getInt("CompletedToday"));
                stats.setCriticalWaiting(rs.getInt("CriticalWaiting"));
                
                // Severity Breakdown
                stats.setCriticalCount(rs.getInt("CriticalWaiting")); // Same count
                stats.setUrgentCount(rs.getInt("UrgentCount"));
                stats.setModerateCount(rs.getInt("ModerateCount"));
                stats.setLowCount(rs.getInt("LowCount"));

                String lastPatient = rs.getString("LastPatientName");
                if (lastPatient != null) {
                    stats.setLastPatientName(lastPatient);
                }
            }
        }
        return stats;
    }

    @Override
    public List<Patient> getRecentPatients(int limit) throws SQLException {
        List<Patient> patients = new ArrayList<>();
        
        String sql = "SELECT TOP (?) PatientID, FullName, Age, EmergencyType, EmergencySeverity, PriorityScore, Status, RegisteredAt " +
                     "FROM Patient " +
                     "ORDER BY RegisteredAt DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, limit);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Patient patient = new Patient();
                    patient.setPatientId(rs.getInt("PatientID"));
                    patient.setFullName(rs.getString("FullName"));
                    patient.setAge(rs.getInt("Age"));
                    patient.setEmergencyType(rs.getString("EmergencyType"));
                    patient.setEmergencySeverity(rs.getString("EmergencySeverity"));
                    patient.setPriorityScore(rs.getInt("PriorityScore"));
                    patient.setStatus(rs.getString("Status"));
                    patient.setRegisteredAt(rs.getTimestamp("RegisteredAt"));
                    patients.add(patient);
                }
            }
        }
        return patients;
    }
}
