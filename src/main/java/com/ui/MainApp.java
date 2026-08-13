package com.ui;

import com.model.Patient;
import com.model.Staff;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Main JavaFX Application wrapper.
 * Manages the primary Stage and orchestrates navigation transitions.
 * Uses a single persistent Scene for all maximized screens to prevent
 * window geometry recalculation on tab switches.
 */
public class MainApp extends Application {

    private static MainApp instance;
    private Stage primaryStage;
    private Scene appScene;  // Single persistent scene for maximized screens
    private LoginView loginView;
    private PatientRegistrationView registrationView;
    private DashboardView dashboardView;
    private EmergencyQueueView queueView;
    private PatientRecordsView recordsView;
    private TreatmentView treatmentView;
    private ReportsView reportsView;

    public static MainApp getInstance() {
        return instance;
    }

    @Override
    public void start(Stage primaryStage) {
        instance = this;
        this.primaryStage = primaryStage;

        // Load and set the application icon (window/taskbar icon)
        try {
            java.io.InputStream iconStream = getClass().getResourceAsStream("/images/app-icon.png");
            if (iconStream != null) {
                primaryStage.getIcons().add(new javafx.scene.image.Image(iconStream));
            }
        } catch (Exception e) {
            System.err.println("Could not load application icon: " + e.getMessage());
        }

        // Clean process termination when window is closed
        primaryStage.setOnCloseRequest(e -> {
            stop();
            System.exit(0);
        });

        // Show the initial Login screen
        showLoginScreen();
        primaryStage.show();
    }

    /**
     * Navigates to the Login Screen (windowed mode).
     */
    public void showLoginScreen() {
        cleanupViews();

        loginView = new LoginView();
        new LoginController(loginView);

        // Login uses its own dedicated scene (not maximized)
        Scene loginScene = new Scene(loginView, 850, 520);
        primaryStage.setMaximized(false);
        primaryStage.setTitle("Clinical Operations Dashboard - Staff Login");
        primaryStage.setScene(loginScene);
        primaryStage.setResizable(false);
        centerOnScreen(850, 520);

        // Reset the persistent app scene so it gets recreated on next navigation
        appScene = null;
    }

    /**
     * Sets the root of the persistent maximized scene.
     * Creates the scene once, then reuses it for all subsequent navigations.
     */
    private void switchToMaximizedView(javafx.scene.Parent root, String title) {
        if (appScene == null) {
            appScene = new Scene(root);
            primaryStage.setScene(appScene);
            primaryStage.setResizable(true);
            primaryStage.setMaximized(true);
        } else {
            appScene.setRoot(root);
        }
        primaryStage.setTitle(title);
    }

    /**
     * Navigates to the Patient Registration Screen.
     */
    public void showPatientRegistrationScreen(Staff loggedInStaff) {
        cleanupViews();

        registrationView = new PatientRegistrationView(loggedInStaff);
        new PatientRegistrationController(registrationView, loggedInStaff);

        switchToMaximizedView(registrationView, "Emergency Management Console - Patient Registration");
    }

    /**
     * Navigates to the Command Center Dashboard Screen.
     */
    public void showDashboardScreen(Staff loggedInStaff) {
        cleanupViews();

        dashboardView = new DashboardView(loggedInStaff);
        new DashboardController(dashboardView, loggedInStaff);

        switchToMaximizedView(dashboardView, "Emergency Triage Command Center");
    }

    /**
     * Cleanly stops any active canvas or animations before transitioning.
     */
    private void cleanupViews() {
        if (loginView != null) {
            loginView.stopAnimations();
            loginView = null;
        }
        registrationView = null;
        if (dashboardView != null) {
            dashboardView.stopAnimations();
            dashboardView = null;
        }
        if (queueView != null) {
            queueView.stopAnimations();
            queueView = null;
        }
        recordsView = null;
        treatmentView = null;
        reportsView = null;
    }

    /**
     * Navigates to the Live Emergency Queue console.
     */
    public void showEmergencyQueueScreen(Staff loggedInStaff) {
        cleanupViews();

        queueView = new EmergencyQueueView(loggedInStaff);
        new EmergencyQueueController(queueView, loggedInStaff);

        switchToMaximizedView(queueView, "Emergency Triage Command Center - Live Queue");
    }

    /**
     * Navigates to the Patient Records Archive.
     */
    public void showPatientRecordsScreen(Staff loggedInStaff) {
        cleanupViews();

        recordsView = new PatientRecordsView(loggedInStaff);
        new PatientRecordsController(recordsView, loggedInStaff);

        switchToMaximizedView(recordsView, "Emergency Triage Command Center - Patient Records");
    }

    /**
     * Navigates to the Patient Treatment and Doctor Assignment screen.
     */
    public void showTreatmentScreen(Staff loggedInStaff, Patient patient) {
        cleanupViews();

        treatmentView = new TreatmentView(loggedInStaff, patient);
        new TreatmentController(treatmentView, loggedInStaff);

        switchToMaximizedView(treatmentView, "Emergency Triage Command Center - Consultation & Treatment Room");
    }

    /**
     * Navigates to the Reports and Operations Analytics charts.
     */
    public void showReportsScreen(Staff loggedInStaff) {
        cleanupViews();

        reportsView = new ReportsView(loggedInStaff);
        new ReportsController(reportsView, loggedInStaff);

        switchToMaximizedView(reportsView, "Emergency Triage Command Center - Operations Analytics");
    }

    /**
     * Centers the Stage window on the user's monitor screen.
     */
    private void centerOnScreen(double width, double height) {
        primaryStage.setWidth(width);
        primaryStage.setHeight(height);
        
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        primaryStage.setX((bounds.getWidth() - width) / 2);
        primaryStage.setY((bounds.getHeight() - height) / 2);
    }

    @Override
    public void stop() {
        cleanupViews();
    }
}
