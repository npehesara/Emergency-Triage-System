package com.dao;

import com.database.DatabaseConnection;
import com.model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of PatientDAO for Microsoft SQL Server.
 */
public class PatientDAOImpl implements PatientDAO {

    @Override
    public boolean insertPatient(Patient patient) throws SQLException {
        // SQL query with PreparedStatement parameters to prevent SQL Injection
        String sql = "INSERT INTO Patient (" +
                "FullName, Age, Gender, Phone, EmergencyType, " +
                "HeartRate, SpO2, SystolicBP, DiastolicBP, Temperature, " +
                "RespiratoryRate, EmergencySeverity, VitalInstabilityScore, AgeRiskScore, " +
                "WaitingTimeScore, SeverityScore, PriorityScore, Status, " +
                "RegisteredAt, LastPriorityUpdate, CompletedAt, RegisteredBy" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Bind registration fields
            stmt.setString(1, patient.getFullName());
            stmt.setInt(2, patient.getAge());
            stmt.setString(3, patient.getGender());
            stmt.setString(4, patient.getPhone());
            stmt.setString(5, patient.getEmergencyType());

            // Bind vital signs
            stmt.setInt(6, patient.getHeartRate());
            stmt.setInt(7, patient.getSpO2());
            stmt.setInt(8, patient.getSystolicBP());
            stmt.setInt(9, patient.getDiastolicBP());
            stmt.setDouble(10, patient.getTemperature());
            stmt.setInt(11, patient.getRespiratoryRate());

            // Bind clinical priority scoring elements
            stmt.setString(12, patient.getEmergencySeverity());
            stmt.setInt(13, patient.getVitalInstabilityScore());
            stmt.setInt(14, patient.getAgeRiskScore());
            stmt.setInt(15, patient.getWaitingTimeScore());
            stmt.setInt(16, patient.getSeverityScore());
            stmt.setInt(17, patient.getPriorityScore());

            // Bind system state variables
            stmt.setString(18, patient.getStatus());
            stmt.setTimestamp(19, patient.getRegisteredAt());
            stmt.setTimestamp(20, patient.getLastPriorityUpdate());

            if (patient.getCompletedAt() != null) {
                stmt.setTimestamp(21, patient.getCompletedAt());
            } else {
                stmt.setNull(21, Types.TIMESTAMP);
            }

            stmt.setInt(22, patient.getRegisteredBy());

            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;
        }
    }

    @Override
    public List<Patient> getWaitingPatients() throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM Patient WHERE Status = 'Waiting'";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Patient p = new Patient();
                p.setPatientId(rs.getInt("PatientID"));
                p.setFullName(rs.getString("FullName"));
                p.setAge(rs.getInt("Age"));
                p.setGender(rs.getString("Gender"));
                p.setPhone(rs.getString("Phone"));
                p.setEmergencyType(rs.getString("EmergencyType"));
                p.setHeartRate(rs.getInt("HeartRate"));
                p.setSpO2(rs.getInt("SpO2"));
                p.setSystolicBP(rs.getInt("SystolicBP"));
                p.setDiastolicBP(rs.getInt("DiastolicBP"));
                p.setTemperature(rs.getDouble("Temperature"));
                p.setRespiratoryRate(rs.getInt("RespiratoryRate"));
                p.setEmergencySeverity(rs.getString("EmergencySeverity"));
                p.setVitalInstabilityScore(rs.getInt("VitalInstabilityScore"));
                p.setAgeRiskScore(rs.getInt("AgeRiskScore"));
                p.setWaitingTimeScore(rs.getInt("WaitingTimeScore"));
                p.setSeverityScore(rs.getInt("SeverityScore"));
                p.setPriorityScore(rs.getInt("PriorityScore"));
                p.setStatus(rs.getString("Status"));
                p.setRegisteredAt(rs.getTimestamp("RegisteredAt"));
                p.setLastPriorityUpdate(rs.getTimestamp("LastPriorityUpdate"));
                p.setCompletedAt(rs.getTimestamp("CompletedAt"));
                p.setRegisteredBy(rs.getInt("RegisteredBy"));
                list.add(p);
            }
        }
        return list;
    }

    @Override
    public boolean updatePatientStatus(int patientId, String newStatus, Timestamp completedAt) throws SQLException {
        String sql = "UPDATE Patient SET Status = ?, CompletedAt = ? WHERE PatientID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newStatus);
            if (completedAt != null) {
                stmt.setTimestamp(2, completedAt);
            } else {
                stmt.setNull(2, Types.TIMESTAMP);
            }
            stmt.setInt(3, patientId);
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePatientPriority(int patientId, int newScore, Timestamp updateTime) throws SQLException {
        String sql = "UPDATE Patient SET PriorityScore = ?, LastPriorityUpdate = ? WHERE PatientID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, newScore);
            stmt.setTimestamp(2, updateTime);
            stmt.setInt(3, patientId);
            return stmt.executeUpdate() > 0;
        }
    }

    private Patient mapPatientFromResultSet(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setPatientId(rs.getInt("PatientID"));
        p.setFullName(rs.getString("FullName"));
        p.setAge(rs.getInt("Age"));
        p.setGender(rs.getString("Gender"));
        p.setPhone(rs.getString("Phone"));
        p.setEmergencyType(rs.getString("EmergencyType"));
        p.setHeartRate(rs.getInt("HeartRate"));
        p.setSpO2(rs.getInt("SpO2"));
        p.setSystolicBP(rs.getInt("SystolicBP"));
        p.setDiastolicBP(rs.getInt("DiastolicBP"));
        p.setTemperature(rs.getDouble("Temperature"));
        p.setRespiratoryRate(rs.getInt("RespiratoryRate"));
        p.setEmergencySeverity(rs.getString("EmergencySeverity"));
        p.setVitalInstabilityScore(rs.getInt("VitalInstabilityScore"));
        p.setAgeRiskScore(rs.getInt("AgeRiskScore"));
        p.setWaitingTimeScore(rs.getInt("WaitingTimeScore"));
        p.setSeverityScore(rs.getInt("SeverityScore"));
        p.setPriorityScore(rs.getInt("PriorityScore"));
        p.setStatus(rs.getString("Status"));
        p.setRegisteredAt(rs.getTimestamp("RegisteredAt"));
        p.setLastPriorityUpdate(rs.getTimestamp("LastPriorityUpdate"));
        p.setCompletedAt(rs.getTimestamp("CompletedAt"));
        p.setRegisteredBy(rs.getInt("RegisteredBy"));
        return p;
    }

    @Override
    public List<Patient> searchPatients(String searchVal, String statusFilter, String severityFilter)
            throws SQLException {
        List<Patient> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT p.*, d.FullName AS DoctorName, t.TreatmentStartTime, t.TreatmentEndTime, t.TreatmentNotes "
                        +
                        "FROM Patient p " +
                        "LEFT JOIN Treatment t ON p.PatientID = t.PatientID " +
                        "LEFT JOIN Doctor d ON t.StaffID = d.DoctorID " +
                        "WHERE 1=1 ");

        if (searchVal != null && !searchVal.trim().isEmpty()) {
            sql.append("AND (p.FullName LIKE ? OR CAST(p.PatientID AS VARCHAR) = ?) ");
        }
        if (statusFilter != null && !statusFilter.equals("All")) {
            sql.append("AND p.Status = ? ");
        }
        if (severityFilter != null && !severityFilter.equals("All")) {
            sql.append("AND p.EmergencySeverity = ? ");
        }
        sql.append("ORDER BY p.RegisteredAt DESC");

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            int paramIdx = 1;
            if (searchVal != null && !searchVal.trim().isEmpty()) {
                stmt.setString(paramIdx++, "%" + searchVal.trim() + "%");
                stmt.setString(paramIdx++, searchVal.trim());
            }
            if (statusFilter != null && !statusFilter.equals("All")) {
                stmt.setString(paramIdx++, statusFilter);
            }
            if (severityFilter != null && !severityFilter.equals("All")) {
                stmt.setString(paramIdx++, severityFilter);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Patient p = mapPatientFromResultSet(rs);
                    p.setDoctorName(rs.getString("DoctorName"));
                    p.setTreatmentStartTime(rs.getTimestamp("TreatmentStartTime"));
                    p.setTreatmentEndTime(rs.getTimestamp("TreatmentEndTime"));
                    p.setTreatmentNotes(rs.getString("TreatmentNotes"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    @Override
    public List<Patient> getReportPatients(Timestamp from, Timestamp to) throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT p.*, d.FullName AS DoctorName, t.TreatmentStartTime, t.TreatmentEndTime, t.TreatmentNotes "
                +
                "FROM Patient p " +
                "LEFT JOIN Treatment t ON p.PatientID = t.PatientID " +
                "LEFT JOIN Doctor d ON t.StaffID = d.DoctorID " +
                "WHERE p.RegisteredAt >= ? AND p.RegisteredAt <= ? " +
                "ORDER BY p.RegisteredAt DESC";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, from);
            stmt.setTimestamp(2, to);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Patient p = mapPatientFromResultSet(rs);
                    p.setDoctorName(rs.getString("DoctorName"));
                    p.setTreatmentStartTime(rs.getTimestamp("TreatmentStartTime"));
                    p.setTreatmentEndTime(rs.getTimestamp("TreatmentEndTime"));
                    p.setTreatmentNotes(rs.getString("TreatmentNotes"));
                    list.add(p);
                }
            }
        }
        return list;
    }

    @Override
    public com.model.ReportsStats getReportsStats(Timestamp from, Timestamp to) throws SQLException {
        com.model.ReportsStats stats = new com.model.ReportsStats();

        String sql = "SELECT " +
                "(SELECT COUNT(*) FROM Patient WHERE RegisteredAt >= ? AND RegisteredAt <= ?) AS TotalPatients, " +
                "(SELECT COUNT(*) FROM Patient WHERE EmergencySeverity = 'Critical' AND RegisteredAt >= ? AND RegisteredAt <= ?) AS CriticalCount, "
                +
                "(SELECT COUNT(*) FROM Patient WHERE EmergencySeverity = 'Urgent' AND RegisteredAt >= ? AND RegisteredAt <= ?) AS UrgentCount, "
                +
                "(SELECT COUNT(*) FROM Patient WHERE EmergencySeverity = 'Moderate' AND RegisteredAt >= ? AND RegisteredAt <= ?) AS ModerateCount, "
                +
                "(SELECT COUNT(*) FROM Patient WHERE EmergencySeverity = 'Low' AND RegisteredAt >= ? AND RegisteredAt <= ?) AS LowCount, "
                +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'Waiting' AND RegisteredAt >= ? AND RegisteredAt <= ?) AS WaitingCount, "
                +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'In Treatment' AND RegisteredAt >= ? AND RegisteredAt <= ?) AS TreatmentCount, "
                +
                "(SELECT COUNT(*) FROM Patient WHERE Status = 'Completed' AND RegisteredAt >= ? AND RegisteredAt <= ?) AS CompletedCount, "
                +
                "(SELECT AVG(DATEDIFF(minute, RegisteredAt, CompletedAt)) FROM Patient WHERE Status = 'Completed' AND RegisteredAt >= ? AND RegisteredAt <= ? AND CompletedAt IS NOT NULL) AS AvgWaitTime";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            for (int i = 1; i <= 9; i++) {
                stmt.setTimestamp(2 * i - 1, from);
                stmt.setTimestamp(2 * i, to);
            }

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalPatients(rs.getInt("TotalPatients"));
                    stats.setCriticalCount(rs.getInt("CriticalCount"));
                    stats.setUrgentCount(rs.getInt("UrgentCount"));
                    stats.setModerateCount(rs.getInt("ModerateCount"));
                    stats.setLowCount(rs.getInt("LowCount"));
                    stats.setWaitingCount(rs.getInt("WaitingCount"));
                    stats.setTreatmentCount(rs.getInt("TreatmentCount"));
                    stats.setCompletedCount(rs.getInt("CompletedCount"));
                    stats.setAverageWaitingTime(rs.getDouble("AvgWaitTime"));
                }
            }
        }
        return stats;
    }

    @Override
    public boolean reEvaluatePatient(Patient patient) throws SQLException {
        String sql = "UPDATE Patient SET " +
                "HeartRate = ?, SpO2 = ?, SystolicBP = ?, DiastolicBP = ?, " +
                "Temperature = ?, RespiratoryRate = ?, EmergencySeverity = ?, " +
                "SeverityScore = ?, VitalInstabilityScore = ?, AgeRiskScore = ?, " +
                "PriorityScore = ?, LastPriorityUpdate = ? " +
                "WHERE PatientID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, patient.getHeartRate());
            stmt.setInt(2, patient.getSpO2());
            stmt.setInt(3, patient.getSystolicBP());
            stmt.setInt(4, patient.getDiastolicBP());
            stmt.setDouble(5, patient.getTemperature());
            stmt.setInt(6, patient.getRespiratoryRate());
            stmt.setString(7, patient.getEmergencySeverity());
            stmt.setInt(8, patient.getSeverityScore());
            stmt.setInt(9, patient.getVitalInstabilityScore());
            stmt.setInt(10, patient.getAgeRiskScore());
            stmt.setInt(11, patient.getPriorityScore());
            stmt.setTimestamp(12, patient.getLastPriorityUpdate());
            stmt.setInt(13, patient.getPatientId());
            return stmt.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePatientEscalation(int patientId, int priorityScore, int waitTimeScore) throws SQLException {
        String sql = "UPDATE Patient SET PriorityScore = ?, WaitingTimeScore = ?, LastPriorityUpdate = GETDATE() WHERE PatientID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, priorityScore);
            stmt.setInt(2, waitTimeScore);
            stmt.setInt(3, patientId);
            return stmt.executeUpdate() > 0;
        }
    }
}
