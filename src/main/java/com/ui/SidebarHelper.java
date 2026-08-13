package com.ui;

import com.model.Staff;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Helper to construct a unified left navigation sidebar across screens.
 */
public class SidebarHelper {

    public static VBox createSidebar(Staff loggedInStaff, String activeScreen) {
        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(20, 15, 20, 15));
        sidebar.setStyle("-fx-background-color: #0f172a;"); // Deep Slate Navy

        // Branding Header
        Label lblBrand = new Label("TRIAGE MONITOR");
        lblBrand.setStyle("-fx-text-fill: #38bdf8; -fx-font-weight: bold; -fx-font-size: 15px; -fx-alignment: center; -fx-letter-spacing: 1px;");
        lblBrand.setMaxWidth(Double.MAX_VALUE);
        
        Label lblBrandSub = new Label("Command Console");
        lblBrandSub.setStyle("-fx-text-fill: #64748b; -fx-font-size: 10px; -fx-font-weight: bold; -fx-alignment: center; -fx-padding: 0 0 25 0;");
        lblBrandSub.setMaxWidth(Double.MAX_VALUE);

        sidebar.getChildren().addAll(lblBrand, lblBrandSub);

        // Sidebar Navigation links
        Button btnDash = createSidebarButton("Dashboard", activeScreen.equalsIgnoreCase("Dashboard"));
        btnDash.setOnAction(e -> MainApp.getInstance().showDashboardScreen(loggedInStaff));

        Button btnReg = createSidebarButton("Register Patient", activeScreen.equalsIgnoreCase("Register"));
        btnReg.setOnAction(e -> MainApp.getInstance().showPatientRegistrationScreen(loggedInStaff));

        Button btnQueue = createSidebarButton("Emergency Queue", activeScreen.equalsIgnoreCase("Queue"));
        btnQueue.setOnAction(e -> MainApp.getInstance().showEmergencyQueueScreen(loggedInStaff));

        Button btnRecords = createSidebarButton("Patient Records", activeScreen.equalsIgnoreCase("Records"));
        btnRecords.setOnAction(e -> MainApp.getInstance().showPatientRecordsScreen(loggedInStaff));

        Button btnRep = createSidebarButton("Reports & Analytics", activeScreen.equalsIgnoreCase("Reports"));
        btnRep.setOnAction(e -> MainApp.getInstance().showReportsScreen(loggedInStaff));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // Logged In User details panel
        VBox userPanel = new VBox(3);
        userPanel.setAlignment(Pos.CENTER);
        userPanel.setPadding(new Insets(10));
        userPanel.setStyle("-fx-background-color: #1e293b; -fx-background-radius: 6; -fx-padding: 8;");
        
        Label lblUser = new Label(loggedInStaff.getFullName());
        lblUser.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 11px; -fx-font-weight: bold; -fx-alignment: center;");
        lblUser.setWrapText(true);
        lblUser.setMaxWidth(Double.MAX_VALUE);
        
        Label lblRole = new Label(loggedInStaff.getRole());
        lblRole.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 9px; -fx-alignment: center;");
        lblRole.setMaxWidth(Double.MAX_VALUE);
        
        userPanel.getChildren().addAll(lblUser, lblRole);

        Button btnExit = new Button("LOG OUT");
        btnExit.setStyle("-fx-background-color: #ef4444; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 8 10; -fx-background-radius: 4; -fx-cursor: hand;");
        btnExit.setMaxWidth(Double.MAX_VALUE);
        btnExit.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to log out of the triage console?", ButtonType.YES, ButtonType.NO);
            alert.setTitle("Console Logout");
            alert.setHeaderText(null);
            alert.showAndWait().ifPresent(res -> {
                if (res == ButtonType.YES) {
                    MainApp.getInstance().showLoginScreen();
                }
            });
        });

        sidebar.getChildren().addAll(btnDash, btnReg, btnQueue, btnRecords, btnRep, spacer, userPanel, btnExit);
        return sidebar;
    }

    private static Button createSidebarButton(String text, boolean isActive) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 15, 10, 15));
        
        if (isActive) {
            btn.setStyle(
                "-fx-background-color: #1e293b; " +
                "-fx-text-fill: #38bdf8; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 6; " +
                "-fx-font-size: 12px; " +
                "-fx-cursor: hand;"
            );
        } else {
            btn.setStyle(
                "-fx-background-color: transparent; " +
                "-fx-text-fill: #94a3b8; " +
                "-fx-font-weight: bold; " +
                "-fx-background-radius: 6; " +
                "-fx-font-size: 12px; " +
                "-fx-cursor: hand;"
            );
        }

        btn.setOnMouseEntered(e -> {
            if (!isActive) {
                btn.setStyle(
                    "-fx-background-color: #1e293b; " +
                    "-fx-text-fill: #ffffff; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 6; " +
                    "-fx-font-size: 12px; " +
                    "-fx-cursor: hand;"
                );
            }
        });
        
        btn.setOnMouseExited(e -> {
            if (!isActive) {
                btn.setStyle(
                    "-fx-background-color: transparent; " +
                    "-fx-text-fill: #94a3b8; " +
                    "-fx-font-weight: bold; " +
                    "-fx-background-radius: 6; " +
                    "-fx-font-size: 12px; " +
                    "-fx-cursor: hand;"
                );
            }
        });

        return btn;
    }
}
