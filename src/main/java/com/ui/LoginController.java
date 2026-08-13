package com.ui;

import com.dao.StaffDAO;
import com.dao.StaffDAOImpl;
import com.model.Staff;
import javafx.animation.PauseTransition;
import javafx.concurrent.Task;
import javafx.util.Duration;

import java.sql.SQLException;

/**
 * Controller class managing the interactions for the Emergency Triage login
 * screen.
 * Implements client-side validations, asynchronous database authentication,
 * and elegant error/success rendering.
 */
public class LoginController {

    private final LoginView view;
    private final StaffDAO staffDAO;

    public LoginController(LoginView view) {
        this.view = view;
        this.staffDAO = new StaffDAOImpl();
        initEventHandlers();
    }

    /**
     * Attaches action handlers to UI elements in the view.
     */
    private void initEventHandlers() {
        view.getLoginButton().setOnAction(e -> handleLogin());
    }

    /**
     * Executes the validation and authentication process.
     */
    private void handleLogin() {
        view.clearMessage();

        String username = view.getUsername();
        String password = view.getPassword();

        // 1. Validate empty fields
        if (username.isEmpty()) {
            view.showMessage("Validation Failed: Username cannot be empty.", true);
            return;
        }

        if (password.isEmpty()) {
            view.showMessage("Validation Failed: Password cannot be empty.", true);
            return;
        }

        // Disable login button to prevent double-clicks
        view.getLoginButton().setDisable(true);
        view.showMessage("Verifying credentials with SQL Server...", false);

        // 2. Perform authentication on a background thread to prevent UI freezing
        Task<Staff> authTask = new Task<>() {
            @Override
            protected Staff call() throws SQLException {
                return staffDAO.authenticate(username, password);
            }
        };

        // On successful authentication response
        authTask.setOnSucceeded(event -> {
            view.getLoginButton().setDisable(false);
            Staff staff = authTask.getValue();
            if (staff != null) {
                // Display success message and role temporarily (as requested)
                view.showMessage("Login Successful!\nWelcome, " + staff.getFullName() + " (" + staff.getRole()
                        + ").\nInitializing system dashboard...", false);

                // Pause briefly to let the user see the success feedback, then switch screens
                PauseTransition pause = new PauseTransition(Duration.seconds(1.2));
                pause.setOnFinished(e -> MainApp.getInstance().showDashboardScreen(staff));
                pause.play();
            } else {
                view.showMessage("Authentication Failed: Invalid username/password or account is deactivated.", true);
            }
        });

        // On SQL Exception or other failures
        authTask.setOnFailed(event -> {
            view.getLoginButton().setDisable(false);
            Throwable exception = authTask.getException();

            if (exception instanceof SQLException) {
                // Graceful handling of database connection errors
                view.showMessage("Database Error: Could not connect to SQL Server.\nDetails: " + exception.getMessage(),
                        true);
            } else {
                view.showMessage("System Error: An unexpected error occurred: " + exception.getMessage(), true);
            }
            exception.printStackTrace();
        });

        // Start background worker thread
        new Thread(authTask).start();
    }
}
