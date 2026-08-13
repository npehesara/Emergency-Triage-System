package com.ui;

import com.model.DashboardStats;
import com.model.Patient;
import com.model.Staff;
import com.service.DashboardService;
import javafx.concurrent.Task;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.sql.SQLException;
import java.util.List;

/**
 * Controller class coordinating Dashboard data loading and user actions.
 */
public class DashboardController {

    private final DashboardView view;
    private final Staff loggedInStaff;
    private final DashboardService dashboardService;

    public DashboardController(DashboardView view, Staff loggedInStaff) {
        this.view = view;
        this.loggedInStaff = loggedInStaff;
        this.dashboardService = new DashboardService();

        initEventHandlers();
        loadDashboardData();
    }

    /**
     * Binds action listeners to dashboard button triggers.
     */
    private void initEventHandlers() {
        view.getRegisterPatientButton().setOnAction(e -> handleRegisterPatient());
        view.getLogoutButton().setOnAction(e -> handleLogout());

        // Binds actions
        view.getEmergencyQueueButton().setOnAction(e -> handleEmergencyQueue());
        view.getPatientRecordsButton().setOnAction(e -> MainApp.getInstance().showPatientRecordsScreen(loggedInStaff));
        view.getTreatmentButton().setOnAction(e -> handleTreatmentButton());
        view.getReportsButton().setOnAction(e -> MainApp.getInstance().showReportsScreen(loggedInStaff));
    }

    private void handleTreatmentButton() {
        Task<Patient> findTask = new Task<>() {
            @Override
            protected Patient call() throws Exception {
                List<Patient> active = new com.dao.PatientDAOImpl().searchPatients("", "In Treatment", "All");
                if (!active.isEmpty()) {
                    return active.get(0);
                }
                return null;
            }
        };
        findTask.setOnSucceeded(e -> {
            Patient active = findTask.getValue();
            if (active != null) {
                MainApp.getInstance().showTreatmentScreen(loggedInStaff, active);
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING,
                    "No patient is currently in treatment.\n" +
                    "Please navigate to the Live Emergency Queue to call the next patient.");
                alert.setTitle("Treatment Console");
                alert.setHeaderText(null);
                alert.showAndWait();
            }
        });
        new Thread(findTask).start();
    }

    /**
     * Navigates to the Live Emergency Queue console.
     */
    private void handleEmergencyQueue() {
        MainApp.getInstance().showEmergencyQueueScreen(loggedInStaff);
    }

    /**
     * Fetches clinical statistics and recent patient list from the database asynchronously.
     */
    private void loadDashboardData() {
        Task<Void> loadTask = new Task<>() {
            private DashboardStats stats;
            private List<Patient> recentPatients;

            @Override
            protected Void call() throws SQLException {
                stats = dashboardService.getStats();
                recentPatients = dashboardService.getRecentPatients(10);
                return null;
            }

            @Override
            protected void succeeded() {
                super.succeeded();
                // Render the retrieved live metrics onto the Dashboard View
                view.renderStats(stats, recentPatients);
            }

            @Override
            protected void failed() {
                super.failed();
                Throwable exception = getException();
                showErrorAlert("Dashboard Update Failed", 
                    "Unable to load live command center data.\n" +
                    "Details: " + exception.getMessage() + "\n" +
                    "Please verify database connection status.");
                exception.printStackTrace();
            }
        };

        // Start loading database statistics in a background worker thread
        new Thread(loadTask).start();
    }

    /**
     * Navigates to the Patient Registration Console.
     */
    private void handleRegisterPatient() {
        MainApp.getInstance().showPatientRegistrationScreen(loggedInStaff);
    }

    /**
     * Logs out the user and returns to the Login screen.
     */
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to log out of the command center?", ButtonType.YES, ButtonType.NO);
        alert.setTitle("Command Center - Logout");
        alert.setHeaderText(null);
        alert.showAndWait().ifPresent(res -> {
            if (res == ButtonType.YES) {
                MainApp.getInstance().showLoginScreen();
            }
        });
    }

    /**
     * Displays a placeholder notice for clinical modules to be implemented in future phases.
     */
    private void showPlaceholderAlert(String moduleName) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("System Operations - Integration Status");
        alert.setHeaderText(moduleName + " Module");
        alert.setContentText("This clinical operations module is undergoing queue model verification.\n" +
                "It will be integrated with the custom Max-Heap engine in the next development cycle.");
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
