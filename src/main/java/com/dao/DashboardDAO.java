package com.dao;

import com.model.DashboardStats;
import com.model.Patient;

import java.sql.SQLException;
import java.util.List;

/**
 * Data Access Object interface for Triage Dashboard metrics and feeds.
 */
public interface DashboardDAO {

    /**
     * Retrieves aggregated clinical statistics from SQL Server.
     *
     * @return DashboardStats containing the counts and metadata
     * @throws SQLException If a database error occurs
     */
    DashboardStats getStats() throws SQLException;

    /**
     * Retrieves the most recently registered patients from SQL Server.
     *
     * @param limit Maximum number of records to retrieve
     * @return List of Patient objects
     * @throws SQLException If a database error occurs
     */
    List<Patient> getRecentPatients(int limit) throws SQLException;
}
