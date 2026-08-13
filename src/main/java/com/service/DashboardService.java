package com.service;

import com.dao.DashboardDAO;
import com.dao.DashboardDAOImpl;
import com.model.DashboardStats;
import com.model.Patient;

import java.sql.SQLException;
import java.util.List;

/**
 * Service class orchestrating Triage Command Center Dashboard data queries.
 */
public class DashboardService {

    private final DashboardDAO dashboardDAO;

    public DashboardService() {
        this.dashboardDAO = new DashboardDAOImpl();
    }

    /**
     * Retrieves the aggregates and clinical stats for the Command Center Dashboard.
     *
     * @return DashboardStats DTO
     * @throws SQLException If database access fails
     */
    public DashboardStats getStats() throws SQLException {
        return dashboardDAO.getStats();
    }

    /**
     * Retrieves a feed of recently registered patients.
     *
     * @param limit Maximum patient records to fetch
     * @return List of Patient records
     * @throws SQLException If database access fails
     */
    public List<Patient> getRecentPatients(int limit) throws SQLException {
        return dashboardDAO.getRecentPatients(limit);
    }
}
