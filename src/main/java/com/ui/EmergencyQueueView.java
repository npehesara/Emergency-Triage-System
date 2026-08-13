package com.ui;

import com.model.Patient;
import com.model.Staff;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * JavaFX View representing the Live Emergency Queue console.
 * Visualizes the root patient of the custom Max-Heap and displays
 * the queue order and heap array diagnostics.
 */
public class EmergencyQueueView extends BorderPane {

    private final Staff loggedInStaff;
    private final ObservableList<Patient> queueData = FXCollections.observableArrayList();
    private EmergencyQueueController controller;
    private VBox vboxAlertsList;

    // SVG Icons
    private static final String BACK_ICON_PATH = "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z";
    private static final String LOGOUT_ICON_PATH = "M16 17v-3H9v-4h7V7l5 5-5 5M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4v2H5v14h4v2z";
    private static final String MEDICAL_CROSS_PATH = "M9 3h6v6h6v6h-6v6H9v-6H3V9h6Z";

    // Top Bar Buttons
    private Button btnBack;
    private Button btnLogout;

    // NEXT PATIENT banner components
    private VBox nextPatientCard;
    private Label lblNextName;
    private Label lblNextSeverity;
    private Label lblNextComplaint;
    private Label lblNextAgeGender;
    private Label lblNextScore;
    private Button btnCallPatient;

    // Table View
    private TableView<Patient> tableQueue;

    // Override Panel
    private Label lblSelectedPatientName;
    private TextField txtNewScore;
    private Button btnUpdatePriority;

    // Heap Diagnostics
    private Label lblHeapNodeCount;
    private TextArea txtAreaHeapDiagnostics;

    public EmergencyQueueView(Staff loggedInStaff) {
        this.loggedInStaff = loggedInStaff;

        // Apply external stylesheet
        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        buildTopBar();
        buildContent();
        this.setLeft(SidebarHelper.createSidebar(loggedInStaff, "Queue"));
    }

    /**
     * Builds header with back button, operator details, and logout.
     */
    private void buildTopBar() {
        HBox header = new HBox(20);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPrefHeight(65);

        // Logo
        SVGPath medicalLogo = new SVGPath();
        medicalLogo.setContent(MEDICAL_CROSS_PATH);
        medicalLogo.setFill(Color.web("#e63946"));

        VBox titleBox = new VBox(2);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        Label lblTitle = new Label("EMERGENCY TRIAGE SYSTEM");
        lblTitle.getStyleClass().add("header-title");
        Label lblSubtitle = new Label("|   Live Emergency Priority Queue");
        lblSubtitle.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(lblTitle, lblSubtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Controls Box
        HBox controls = new HBox(12);
        controls.setAlignment(Pos.CENTER_RIGHT);

        Label lblUser = new Label("Staff: " + loggedInStaff.getFullName());
        lblUser.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 12px; -fx-font-weight: bold; -fx-padding: 0 10px 0 0;");

        btnBack = new Button("BACK TO DASHBOARD");
        btnBack.getStyleClass().add("btn-secondary-outline");
        SVGPath backIcon = new SVGPath();
        backIcon.setContent(BACK_ICON_PATH);
        backIcon.setFill(Color.WHITE);
        backIcon.setScaleX(0.8);
        backIcon.setScaleY(0.8);
        btnBack.setGraphic(backIcon);

        btnLogout = new Button("LOG OUT");
        btnLogout.getStyleClass().add("btn-secondary-outline");
        SVGPath logoutIcon = new SVGPath();
        logoutIcon.setContent(LOGOUT_ICON_PATH);
        logoutIcon.setFill(Color.WHITE);
        logoutIcon.setScaleX(0.8);
        logoutIcon.setScaleY(0.8);
        btnLogout.setGraphic(logoutIcon);

        controls.getChildren().addAll(lblUser, btnBack, btnLogout);
        header.getChildren().addAll(medicalLogo, titleBox, spacer, controls);
        this.setTop(header);
    }

    /**
     * Builds the main live queue and diagnostic panel.
     */
    private void buildContent() {
        VBox layoutContainer = new VBox(20);
        layoutContainer.getStyleClass().add("queue-layout-container");
        layoutContainer.setPadding(new Insets(20));

        // 1. NEXT PATIENT banner panel
        nextPatientCard = new VBox(10);
        nextPatientCard.getStyleClass().addAll("next-patient-card", "next-patient-card-empty");

        Label lblSectionHeader = new Label("NEXT PATIENT FOR TREATMENT (MAX-HEAP ROOT)");
        lblSectionHeader.getStyleClass().add("next-patient-header");

        GridPane nextGrid = new GridPane();
        nextGrid.setHgap(20);
        
        ColumnConstraints infoCol = new ColumnConstraints();
        infoCol.setHgrow(Priority.ALWAYS);
        ColumnConstraints scoreCol = new ColumnConstraints(120);
        ColumnConstraints buttonCol = new ColumnConstraints(200);
        nextGrid.getColumnConstraints().addAll(infoCol, scoreCol, buttonCol);

        // Left info
        VBox infoBox = new VBox(5);
        lblNextName = new Label("No Patients Waiting");
        lblNextName.getStyleClass().add("next-patient-name");
        
        HBox detailsRow = new HBox(15);
        detailsRow.setAlignment(Pos.CENTER_LEFT);
        lblNextSeverity = new Label("Triage Clear");
        lblNextSeverity.getStyleClass().add("tag-badge");
        lblNextSeverity.setStyle("-fx-background-color: #64748b;");
        lblNextAgeGender = new Label("Age: -- | Gender: --");
        lblNextAgeGender.setStyle("-fx-text-fill: #475569; -fx-font-weight: bold; -fx-font-size: 13px;");
        detailsRow.getChildren().addAll(lblNextSeverity, lblNextAgeGender);

        lblNextComplaint = new Label("No complaints logged.");
        lblNextComplaint.setStyle("-fx-text-fill: #64748b; -fx-font-style: italic; -fx-font-size: 13px;");
        infoBox.getChildren().addAll(lblNextName, detailsRow, lblNextComplaint);

        // Middle Score badge
        lblNextScore = new Label("--");
        lblNextScore.getStyleClass().add("next-patient-score-badge");
        VBox scoreWrapper = new VBox(4, new Label("PRIORITY"), lblNextScore);
        scoreWrapper.setAlignment(Pos.CENTER);
        scoreWrapper.setStyle("-fx-background-color: #f8fafc; -fx-padding: 8; -fx-background-radius: 6; -fx-border-color: #cbd5e1; -fx-border-width: 1; -fx-border-radius: 6;");

        // Right button
        btnCallPatient = new Button("CALL PATIENT");
        btnCallPatient.getStyleClass().add("btn-call");
        btnCallPatient.setMaxWidth(Double.MAX_VALUE);
        btnCallPatient.setDisable(true);

        nextGrid.add(infoBox, 0, 0);
        nextGrid.add(scoreWrapper, 1, 0);
        nextGrid.add(btnCallPatient, 2, 0);

        nextPatientCard.getChildren().addAll(lblSectionHeader, nextGrid);

        // 2. Queue List Table + Override / Diagnostic Sidebar
        GridPane splitGrid = new GridPane();
        splitGrid.setHgap(20);

        ColumnConstraints tableCol = new ColumnConstraints();
        tableCol.setPercentWidth(70);
        ColumnConstraints sideCol = new ColumnConstraints();
        sideCol.setPercentWidth(30);
        splitGrid.getColumnConstraints().addAll(tableCol, sideCol);

        // Table
        VBox tableBox = new VBox(10);
        Label lblTableTitle = new Label("TRIAGE PRIORITY ORDER LIST (HEAP SORTED FEED)");
        lblTableTitle.getStyleClass().add("section-card-title");

        tableQueue = new TableView<>(queueData);
        tableQueue.setPrefHeight(400);

        // Columns
        TableColumn<Patient, Integer> colPosition = new TableColumn<>("Pos");
        colPosition.setPrefWidth(45);
        colPosition.setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");
        colPosition.setCellValueFactory(cellData -> new ReadOnlyObjectWrapper<>(tableQueue.getItems().indexOf(cellData.getValue()) + 1));

        TableColumn<Patient, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colId.setPrefWidth(45);

        TableColumn<Patient, String> colName = new TableColumn<>("Patient Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(125);

        TableColumn<Patient, Integer> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colAge.setPrefWidth(45);

        TableColumn<Patient, String> colType = new TableColumn<>("Complaint / Symptoms");
        colType.setCellValueFactory(new PropertyValueFactory<>("emergencyType"));
        colType.setPrefWidth(160);

        TableColumn<Patient, String> colSeverity = new TableColumn<>("Severity");
        colSeverity.setCellValueFactory(new PropertyValueFactory<>("emergencySeverity"));
        colSeverity.setPrefWidth(90);
        colSeverity.setCellFactory(column -> new TableCell<Patient, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    badge.getStyleClass().add("tag-badge");
                    if (item.equalsIgnoreCase("Critical")) {
                        badge.getStyleClass().add("tag-badge-critical");
                    } else if (item.equalsIgnoreCase("Urgent")) {
                        badge.getStyleClass().add("tag-badge-urgent");
                    } else if (item.equalsIgnoreCase("Moderate")) {
                        badge.getStyleClass().add("tag-badge-moderate");
                    } else {
                        badge.getStyleClass().add("tag-badge-low");
                    }
                    setGraphic(badge);
                }
            }
        });

        TableColumn<Patient, Integer> colScore = new TableColumn<>("Score");
        colScore.setCellValueFactory(new PropertyValueFactory<>("priorityScore"));
        colScore.setPrefWidth(55);
        colScore.setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");

        TableColumn<Patient, Object> colTime = new TableColumn<>("Registered At");
        colTime.setCellValueFactory(new PropertyValueFactory<>("registeredAt"));
        colTime.setPrefWidth(120);
        colTime.setCellFactory(column -> new TableCell<Patient, Object>() {
            private final SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss (yyyy-dd)");
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(format.format((Date) item));
                }
            }
        });

        tableQueue.getColumns().addAll(colPosition, colId, colName, colAge, colType, colSeverity, colScore, colTime);
        tableBox.getChildren().addAll(lblTableTitle, tableQueue);
        splitGrid.add(tableBox, 0, 0);

        // Sidebar
        VBox sideBox = new VBox(20);

        // Diagnostic Banner: MAX-HEAP ACTIVE
        Label lblHeapActiveBadge = new Label("MAX-HEAP PRIORITY PIPELINE ACTIVE");
        lblHeapActiveBadge.getStyleClass().add("queue-badge-heap");
        lblHeapActiveBadge.setMaxWidth(Double.MAX_VALUE);
        lblHeapActiveBadge.setAlignment(Pos.CENTER);

        // Override Form Card
        VBox cardOverride = new VBox(12);
        cardOverride.getStyleClass().add("section-card");
        
        Label lblOverrideTitle = new Label("ACUITY PRIORITY OVERRIDE");
        lblOverrideTitle.getStyleClass().add("section-card-title");

        Label lblSelText = new Label("Selected Patient:");
        lblSelText.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        lblSelectedPatientName = new Label("No Patient Selected");
        lblSelectedPatientName.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        VBox selectContainer = new VBox(2, lblSelText, lblSelectedPatientName);
        selectContainer.setStyle("-fx-background-color: #f8fafc; -fx-padding: 8; -fx-background-radius: 4; -fx-border-color: #e2e8f0; -fx-border-width: 1;");

        Label lblScoreText = new Label("New Priority Score (0 - 150):");
        lblScoreText.setStyle("-fx-font-size: 11px; -fx-text-fill: #475569; -fx-font-weight: bold;");
        txtNewScore = new TextField();
        txtNewScore.setPromptText("Enter priority value");
        txtNewScore.setDisable(true);

        btnUpdatePriority = new Button("RE-EVALUATE CLINICAL PRIORITY");
        btnUpdatePriority.getStyleClass().add("btn-primary");
        btnUpdatePriority.setMaxWidth(Double.MAX_VALUE);
        btnUpdatePriority.setDisable(true);

        cardOverride.getChildren().addAll(lblOverrideTitle, selectContainer, btnUpdatePriority);

        // Heap Diagnostics Card
        VBox cardDiag = new VBox(12);
        cardDiag.getStyleClass().add("section-card");

        Label lblDiagTitle = new Label("MAX-HEAP ARRAY DIAGNOSTICS");
        lblDiagTitle.getStyleClass().add("section-card-title");

        lblHeapNodeCount = new Label("Total Nodes in Tree: 0");
        lblHeapNodeCount.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");

        txtAreaHeapDiagnostics = new TextArea();
        txtAreaHeapDiagnostics.setEditable(false);
        txtAreaHeapDiagnostics.setWrapText(true);
        txtAreaHeapDiagnostics.setPrefHeight(150);
        txtAreaHeapDiagnostics.setStyle("-fx-font-family: 'Courier New', monospace; -fx-font-size: 11px;");

        cardDiag.getChildren().addAll(lblDiagTitle, lblHeapNodeCount, txtAreaHeapDiagnostics);

        // Alerts Card
        VBox cardAlerts = new VBox(10);
        cardAlerts.getStyleClass().add("section-card");
        Label lblAlertsTitle = new Label("EMERGENCY ALERTS & NOTIFICATIONS");
        lblAlertsTitle.getStyleClass().add("section-card-title");

        vboxAlertsList = new VBox(8);
        vboxAlertsList.setAlignment(Pos.TOP_LEFT);

        cardAlerts.getChildren().addAll(lblAlertsTitle, vboxAlertsList);

        sideBox.getChildren().addAll(lblHeapActiveBadge, cardOverride, cardDiag, cardAlerts);
        splitGrid.add(sideBox, 1, 0);

        layoutContainer.getChildren().addAll(nextPatientCard, splitGrid);
        this.setCenter(layoutContainer);
    }

    /**
     * Renders queue elements in the view.
     */
    public void renderQueue(Patient nextPatient, List<Patient> sortedPatients, String heapDebugString) {
        // Next Patient Banner
        nextPatientCard.getStyleClass().removeAll("next-patient-card-critical", "next-patient-card-urgent", "next-patient-card-moderate", "next-patient-card-low", "next-patient-card-empty");

        if (nextPatient != null) {
            lblNextName.setText(nextPatient.getFullName());
            lblNextSeverity.setText(nextPatient.getEmergencySeverity().toUpperCase());
            
            // Apply correct severity border color
            String severity = nextPatient.getEmergencySeverity();
            lblNextSeverity.getStyleClass().removeAll("tag-badge-critical", "tag-badge-urgent", "tag-badge-moderate", "tag-badge-low");
            if (severity.equalsIgnoreCase("Critical")) {
                nextPatientCard.getStyleClass().add("next-patient-card-critical");
                lblNextSeverity.getStyleClass().add("tag-badge-critical");
            } else if (severity.equalsIgnoreCase("Urgent")) {
                nextPatientCard.getStyleClass().add("next-patient-card-urgent");
                lblNextSeverity.getStyleClass().add("tag-badge-urgent");
            } else if (severity.equalsIgnoreCase("Moderate")) {
                nextPatientCard.getStyleClass().add("next-patient-card-moderate");
                lblNextSeverity.getStyleClass().add("tag-badge-moderate");
            } else {
                nextPatientCard.getStyleClass().add("next-patient-card-low");
                lblNextSeverity.getStyleClass().add("tag-badge-low");
            }

            lblNextAgeGender.setText("Age: " + nextPatient.getAge() + " | Gender: " + nextPatient.getGender() + " | Phone: " + nextPatient.getPhone());
            lblNextComplaint.setText("Clinical Complaint: " + nextPatient.getEmergencyType());
            lblNextScore.setText(String.valueOf(nextPatient.getPriorityScore()));
            btnCallPatient.setDisable(false);
        } else {
            lblNextName.setText("No Patients Waiting");
            lblNextSeverity.setText("TRIAGE CLEAR");
            lblNextSeverity.getStyleClass().removeAll("tag-badge-critical", "tag-badge-urgent", "tag-badge-moderate", "tag-badge-low");
            nextPatientCard.getStyleClass().add("next-patient-card-empty");
            lblNextAgeGender.setText("Age: -- | Gender: --");
            lblNextComplaint.setText("No active triage complaints.");
            lblNextScore.setText("--");
            btnCallPatient.setDisable(true);
        }

        // Table
        queueData.setAll(sortedPatients);
        tableQueue.refresh();

        // Heap Diagnostics
        lblHeapNodeCount.setText("Total Nodes in Tree: " + sortedPatients.size());
        txtAreaHeapDiagnostics.setText(heapDebugString);
    }

    public void setController(EmergencyQueueController controller) {
        this.controller = controller;
    }

    /**
     * Renders active triage notifications and long wait alerts.
     */
    public void renderAlerts(List<String> alerts) {
        vboxAlertsList.getChildren().clear();
        if (alerts.isEmpty()) {
            Label lblOk = new Label("SYSTEM ONLINE\nDATABASE CONNECTED");
            lblOk.setStyle("-fx-text-fill: #10b981; -fx-font-weight: bold; -fx-font-size: 11px; -fx-alignment: center; -fx-padding: 5;");
            lblOk.setMaxWidth(Double.MAX_VALUE);
            vboxAlertsList.getChildren().add(lblOk);
        } else {
            for (String alert : alerts) {
                Label lblAlert = new Label(alert);
                lblAlert.setWrapText(true);
                lblAlert.setStyle(
                    "-fx-background-color: #fef2f2; " +
                    "-fx-border-color: #ef4444; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 4; " +
                    "-fx-background-radius: 4; " +
                    "-fx-padding: 8; " +
                    "-fx-text-fill: #b91c1c; " +
                    "-fx-font-weight: bold; " +
                    "-fx-font-size: 10px;"
                );
                lblAlert.setMaxWidth(Double.MAX_VALUE);
                vboxAlertsList.getChildren().add(lblAlert);
            }
        }
    }

    /**
     * Stop animations (placeholder if needed in cleanupViews)
     */
    public void stopAnimations() {
        if (controller != null) {
            controller.stopTimer();
        }
    }

    // Getters for Controllers
    public Button getBackButton() { return btnBack; }
    public Button getLogoutButton() { return btnLogout; }
    public Button getCallPatientButton() { return btnCallPatient; }
    public Button getUpdatePriorityButton() { return btnUpdatePriority; }
    
    public TableView<Patient> getTableQueue() { return tableQueue; }
    public TextField getTxtNewScore() { return txtNewScore; }
    public Label getLblSelectedPatientName() { return lblSelectedPatientName; }
}
