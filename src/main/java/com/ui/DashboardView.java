package com.ui;

import com.model.Patient;
import com.model.Staff;
import com.model.DashboardStats;
import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;

/**
 * Main JavaFX View for the Triage Command Center Dashboard.
 * Integrates live metrics cards, recent patients TableView, severity bars,
 * alert indicators, quick actions, and a live mini ECG heartbeat feed.
 */
public class DashboardView extends BorderPane {

    private final Staff loggedInStaff;
    private final ObservableList<Patient> recentPatientsData = FXCollections.observableArrayList();

    // SVG Medical Icons
    private static final String MEDICAL_CROSS_PATH = "M9 3h6v6h6v6h-6v6H9v-6H3V9h6Z";
    private static final String LOGOUT_ICON_PATH = "M16 17v-3H9v-4h7V7l5 5-5 5M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4v2H5v14h4v2z";
    private static final String USER_ICON_PATH = "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z";

    // Top Bar Components
    private Label lblDateTime;
    private Button btnLogout;

    // Stat Value Labels
    private Label lblValTotalWaiting;
    private Label lblValCriticalCases;
    private Label lblValInTreatment;
    private Label lblValCompletedToday;

    // Severity Meter Bars
    private ProgressBar progressCritical;
    private ProgressBar progressUrgent;
    private ProgressBar progressModerate;
    private ProgressBar progressLow;
    private Label lblCountCritical;
    private Label lblCountUrgent;
    private Label lblCountModerate;
    private Label lblCountLow;

    // Recent Patients Table
    private TableView<Patient> tableRecentPatients;

    // Quick Actions
    private Button btnRegisterPatient;
    private Button btnEmergencyQueue;
    private Button btnPatientRecords;
    private Button btnTreatment;
    private Button btnReports;

    // Alert Panel
    private VBox alertCard;
    private Label lblAlertTitle;
    private Label lblAlertDesc;

    // Live Monitor Metrics
    private Label lblMonitorWaitingCount;
    private Label lblMonitorLastPatient;
    private MiniEcgCanvas miniEcg;
    private Timeline clockTimeline;

    public DashboardView(Staff loggedInStaff) {
        this.loggedInStaff = loggedInStaff;

        // Apply global style
        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        buildTopBar();
        buildContent();
        startClock();
        this.setLeft(SidebarHelper.createSidebar(loggedInStaff, "Dashboard"));
    }

    /**
     * Header bar containing clinical Command Center titles, staff details, logout, and live date/time.
     */
    private void buildTopBar() {
        HBox header = new HBox(20);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPrefHeight(65);

        // Branding
        SVGPath medicalLogo = new SVGPath();
        medicalLogo.setContent(MEDICAL_CROSS_PATH);
        medicalLogo.setFill(Color.web("#e63946"));

        VBox titleBox = new VBox(2);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        Label lblTitle = new Label("EMERGENCY TRIAGE COMMAND CENTER");
        lblTitle.getStyleClass().add("header-title");
        lblTitle.setStyle("-fx-font-size: 18px;");
        Label lblSubtitle = new Label("Clinical Operations Dashboard");
        lblSubtitle.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px; -fx-font-weight: bold; -fx-letter-spacing: 0.5px;");
        titleBox.getChildren().addAll(lblTitle, lblSubtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Live Clock
        lblDateTime = new Label();
        lblDateTime.setStyle("-fx-text-fill: #ffffff; -fx-font-family: 'Courier New', monospace; -fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 0 15px 0 0;");

        // Staff Info Badge
        HBox staffBadge = new HBox(8);
        staffBadge.setAlignment(Pos.CENTER_LEFT);
        staffBadge.setStyle("-fx-background-color: rgba(255,255,255,0.06); -fx-padding: 6px 12px; -fx-background-radius: 20px;");
        
        SVGPath userIcon = new SVGPath();
        userIcon.setContent(USER_ICON_PATH);
        userIcon.setFill(Color.web("#85a5cc"));
        userIcon.setScaleX(0.7);
        userIcon.setScaleY(0.7);

        Label lblUser = new Label(loggedInStaff.getFullName() + " (" + loggedInStaff.getRole() + ")");
        lblUser.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 12px; -fx-font-weight: bold;");
        staffBadge.getChildren().addAll(userIcon, lblUser);

        // Logout
        btnLogout = new Button("LOG OUT");
        btnLogout.getStyleClass().add("btn-secondary-outline");
        SVGPath logoutIcon = new SVGPath();
        logoutIcon.setContent(LOGOUT_ICON_PATH);
        logoutIcon.setFill(Color.WHITE);
        logoutIcon.setScaleX(0.8);
        logoutIcon.setScaleY(0.8);
        btnLogout.setGraphic(logoutIcon);

        header.getChildren().addAll(medicalLogo, titleBox, spacer, lblDateTime, staffBadge, btnLogout);
        this.setTop(header);
    }

    /**
     * Assembles the main dashboard grid body.
     */
    private void buildContent() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");

        VBox mainContainer = new VBox(25);
        mainContainer.getStyleClass().add("dashboard-container");

        // 1. Top Row: 4 Statistics Cards
        GridPane statsGrid = new GridPane();
        statsGrid.getStyleClass().add("stats-grid");
        
        // Define percentages for 4 responsive columns
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            statsGrid.getColumnConstraints().add(col);
        }

        lblValTotalWaiting = new Label("00");
        VBox cardWaiting = createStatCard("TOTAL WAITING", lblValTotalWaiting, "Patients currently in queue", "stat-card-waiting");
        
        lblValCriticalCases = new Label("00");
        VBox cardCritical = createStatCard("CRITICAL CASES", lblValCriticalCases, "Require immediate medical care", "stat-card-critical");
        
        lblValInTreatment = new Label("00");
        VBox cardTreatment = createStatCard("IN TREATMENT", lblValInTreatment, "Active physician consultations", "stat-card-treatment");
        
        lblValCompletedToday = new Label("00");
        VBox cardCompleted = createStatCard("COMPLETED TODAY", lblValCompletedToday, "Total discharged / completed cases", "stat-card-completed");

        statsGrid.add(cardWaiting, 0, 0);
        statsGrid.add(cardCritical, 1, 0);
        statsGrid.add(cardTreatment, 2, 0);
        statsGrid.add(cardCompleted, 3, 0);

        // 2. Middle Row: Split Panels
        GridPane splitGrid = new GridPane();
        splitGrid.setHgap(20);

        ColumnConstraints leftCol = new ColumnConstraints();
        leftCol.setPercentWidth(70);
        ColumnConstraints rightCol = new ColumnConstraints();
        rightCol.setPercentWidth(30);
        splitGrid.getColumnConstraints().addAll(leftCol, rightCol);

        // LEFT COLUMN (Triage Overview & Recent Patients Table)
        VBox leftColumnContainer = new VBox(20);

        // Triage Severity Overview Card
        VBox cardSeverityOverview = new VBox(15);
        cardSeverityOverview.getStyleClass().add("section-card");
        Label lblSevTitle = new Label("ACUITY SEVERITY PROFILE (WAITING)");
        lblSevTitle.getStyleClass().add("section-card-title");

        GridPane severityGrid = new GridPane();
        severityGrid.setHgap(15);
        severityGrid.setVgap(10);
        severityGrid.setPadding(new Insets(10, 0, 10, 0));
        
        ColumnConstraints labelCol = new ColumnConstraints(80);
        ColumnConstraints barCol = new ColumnConstraints();
        barCol.setHgrow(Priority.ALWAYS);
        ColumnConstraints countCol = new ColumnConstraints(40);
        severityGrid.getColumnConstraints().addAll(labelCol, barCol, countCol);

        // Critical bar
        Label lblSevCrit = new Label("Critical:");
        lblSevCrit.setStyle("-fx-text-fill: #ef4444; -fx-font-weight: bold; -fx-font-size: 12px;");
        progressCritical = new ProgressBar(0.0);
        progressCritical.setMaxWidth(Double.MAX_VALUE);
        progressCritical.setStyle("-fx-accent: #ef4444;");
        lblCountCritical = new Label("0");
        lblCountCritical.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        severityGrid.addRow(0, lblSevCrit, progressCritical, lblCountCritical);

        // Urgent bar
        Label lblSevUrg = new Label("Urgent:");
        lblSevUrg.setStyle("-fx-text-fill: #f97316; -fx-font-weight: bold; -fx-font-size: 12px;");
        progressUrgent = new ProgressBar(0.0);
        progressUrgent.setMaxWidth(Double.MAX_VALUE);
        progressUrgent.setStyle("-fx-accent: #f97316;");
        lblCountUrgent = new Label("0");
        lblCountUrgent.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        severityGrid.addRow(1, lblSevUrg, progressUrgent, lblCountUrgent);

        // Moderate bar
        Label lblSevMod = new Label("Moderate:");
        lblSevMod.setStyle("-fx-text-fill: #ca8a04; -fx-font-weight: bold; -fx-font-size: 12px;");
        progressModerate = new ProgressBar(0.0);
        progressModerate.setMaxWidth(Double.MAX_VALUE);
        progressModerate.setStyle("-fx-accent: #eab308;");
        lblCountModerate = new Label("0");
        lblCountModerate.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        severityGrid.addRow(2, lblSevMod, progressModerate, lblCountModerate);

        // Low bar
        Label lblSevLow = new Label("Low:");
        lblSevLow.setStyle("-fx-text-fill: #3b82f6; -fx-font-weight: bold; -fx-font-size: 12px;");
        progressLow = new ProgressBar(0.0);
        progressLow.setMaxWidth(Double.MAX_VALUE);
        progressLow.setStyle("-fx-accent: #3b82f6;");
        lblCountLow = new Label("0");
        lblCountLow.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        severityGrid.addRow(3, lblSevLow, progressLow, lblCountLow);

        cardSeverityOverview.getChildren().addAll(lblSevTitle, severityGrid);

        // Recent Patients Card
        VBox cardRecentTable = new VBox(15);
        cardRecentTable.getStyleClass().add("section-card");
        Label lblRecentTitle = new Label("RECENT REGISTERED ADMISSIONS");
        lblRecentTitle.getStyleClass().add("section-card-title");

        tableRecentPatients = new TableView<>(recentPatientsData);
        tableRecentPatients.setPrefHeight(280);
        
        // Define Columns
        TableColumn<Patient, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colId.setPrefWidth(45);
        
        TableColumn<Patient, String> colName = new TableColumn<>("Patient Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(120);

        TableColumn<Patient, Integer> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colAge.setPrefWidth(45);

        TableColumn<Patient, String> colType = new TableColumn<>("Complaint / Symptoms");
        colType.setCellValueFactory(new PropertyValueFactory<>("emergencyType"));
        colType.setPrefWidth(180);

        TableColumn<Patient, String> colSeverity = new TableColumn<>("Severity");
        colSeverity.setCellValueFactory(new PropertyValueFactory<>("emergencySeverity"));
        colSeverity.setPrefWidth(90);
        // Custom Badge renderer for Severity cell
        colSeverity.setCellFactory(column -> new TableCell<Patient, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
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
                    setText(null);
                }
            }
        });

        TableColumn<Patient, Integer> colScore = new TableColumn<>("Score");
        colScore.setCellValueFactory(new PropertyValueFactory<>("priorityScore"));
        colScore.setPrefWidth(55);
        colScore.setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");

        TableColumn<Patient, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(75);

        TableColumn<Patient, Object> colTime = new TableColumn<>("Registered Time");
        colTime.setCellValueFactory(new PropertyValueFactory<>("registeredAt"));
        colTime.setPrefWidth(120);
        colTime.setCellFactory(column -> new TableCell<Patient, Object>() {
            private final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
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

        tableRecentPatients.getColumns().addAll(colId, colName, colAge, colType, colSeverity, colScore, colStatus, colTime);
        cardRecentTable.getChildren().addAll(lblRecentTitle, tableRecentPatients);

        leftColumnContainer.getChildren().addAll(cardSeverityOverview, cardRecentTable);
        splitGrid.add(leftColumnContainer, 0, 0);

        // RIGHT COLUMN (Command Sidebar: Quick Actions, Alerts, Monitoring)
        VBox rightColumnContainer = new VBox(20);

        // Quick Actions Card
        VBox cardActions = new VBox(15);
        cardActions.getStyleClass().add("section-card");
        Label lblActTitle = new Label("QUICK ACTIONS");
        lblActTitle.getStyleClass().add("section-card-title");

        GridPane actionGrid = new GridPane();
        actionGrid.getStyleClass().add("action-grid");
        
        ColumnConstraints actCol = new ColumnConstraints();
        actCol.setPercentWidth(100);
        actionGrid.getColumnConstraints().add(actCol);

        btnRegisterPatient = new Button("+  REGISTER NEW PATIENT");
        btnRegisterPatient.getStyleClass().add("btn-action-primary");
        btnRegisterPatient.setMaxWidth(Double.MAX_VALUE);

        btnEmergencyQueue = new Button("Clinical Priority Queue");
        btnEmergencyQueue.getStyleClass().add("btn-action");
        btnEmergencyQueue.setMaxWidth(Double.MAX_VALUE);

        btnPatientRecords = new Button("Patient Records Archive");
        btnPatientRecords.getStyleClass().add("btn-action");
        btnPatientRecords.setMaxWidth(Double.MAX_VALUE);

        btnTreatment = new Button("Consultation & Treatment");
        btnTreatment.getStyleClass().add("btn-action");
        btnTreatment.setMaxWidth(Double.MAX_VALUE);

        btnReports = new Button("Operations Analytics Reports");
        btnReports.getStyleClass().add("btn-action");
        btnReports.setMaxWidth(Double.MAX_VALUE);

        actionGrid.add(btnRegisterPatient, 0, 0);
        actionGrid.add(btnEmergencyQueue, 0, 1);
        actionGrid.add(btnPatientRecords, 0, 2);
        actionGrid.add(btnTreatment, 0, 3);
        actionGrid.add(btnReports, 0, 4);

        cardActions.getChildren().addAll(lblActTitle, actionGrid);

        // Alert Card ("Priority Attention")
        alertCard = new VBox(8);
        alertCard.getStyleClass().addAll("alert-card", "alert-card-normal");
        lblAlertTitle = new Label("Priority Attention Status");
        lblAlertTitle.getStyleClass().add("alert-title-normal");
        lblAlertDesc = new Label("No critical cases currently waiting.");
        lblAlertDesc.getStyleClass().add("alert-desc-normal");
        alertCard.getChildren().addAll(lblAlertTitle, lblAlertDesc);

        // Live Monitoring Card (Heartbeat + dynamic counts)
        VBox cardMonitor = new VBox(15);
        cardMonitor.getStyleClass().add("section-card");
        Label lblMonTitle = new Label("LIVE SYSTEM MONITORING");
        lblMonTitle.getStyleClass().add("section-card-title");

        // Status Indicators HBox
        HBox statusHBox = new HBox(12);
        statusHBox.setAlignment(Pos.CENTER_LEFT);
        
        HBox dotBox = new HBox(6);
        dotBox.setAlignment(Pos.CENTER_LEFT);
        Circle dotOnline = new Circle(4, Color.web("#22c55e"));
        FadeTransition pulse = new FadeTransition(Duration.seconds(1.2), dotOnline);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.3);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();
        Label lblOn = new Label("SYS ONLINE");
        lblOn.setStyle("-fx-font-weight: bold; -fx-font-size: 10px; -fx-text-fill: #15803d;");
        dotBox.getChildren().addAll(dotOnline, lblOn);

        HBox dbBox = new HBox(6);
        dbBox.setAlignment(Pos.CENTER_LEFT);
        Circle dotDb = new Circle(4, Color.web("#22c55e"));
        Label lblDb = new Label("DB CONNECTED");
        lblDb.setStyle("-fx-font-weight: bold; -fx-font-size: 10px; -fx-text-fill: #15803d;");
        dbBox.getChildren().addAll(dotDb, lblDb);

        statusHBox.getChildren().addAll(dotBox, dbBox);

        // Mini ECG Heartbeat Feed
        miniEcg = new MiniEcgCanvas(280, 50);
        miniEcg.start();

        // Monitor Details
        VBox monDetails = new VBox(8);
        monDetails.setPadding(new Insets(5, 0, 0, 0));

        lblMonitorWaitingCount = createMonitorRow(monDetails, "Patients Waiting:", "0");
        lblMonitorLastPatient = createMonitorRow(monDetails, "Last Triage Inflow:", "None");

        cardMonitor.getChildren().addAll(lblMonTitle, statusHBox, miniEcg, monDetails);

        rightColumnContainer.getChildren().addAll(cardActions, alertCard, cardMonitor);
        splitGrid.add(rightColumnContainer, 1, 0);

        mainContainer.getChildren().addAll(statsGrid, splitGrid);
        scrollPane.setContent(mainContainer);

        this.setCenter(scrollPane);
    }

    /**
     * Helper to create statistic cards with dynamic styled borders.
     */
    private VBox createStatCard(String title, Label valLabel, String descText, String styleClass) {
        VBox card = new VBox(3);
        card.getStyleClass().addAll("stat-card", styleClass);
        
        Label lblTitle = new Label(title);
        lblTitle.getStyleClass().add("stat-title");
        
        valLabel.getStyleClass().add("stat-value");
        
        Label lblDesc = new Label(descText);
        lblDesc.getStyleClass().add("stat-desc");

        card.getChildren().addAll(lblTitle, valLabel, lblDesc);
        return card;
    }

    /**
     * Helper to create monitoring rows.
     */
    private Label createMonitorRow(VBox parent, String labelText, String initialValue) {
        HBox row = new HBox();
        row.setStyle("-fx-border-color: transparent transparent #f1f5f9 transparent; -fx-border-width: 0 0 1 0; -fx-padding: 4 0;");
        
        Label lbl = new Label(labelText);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748b; -fx-font-weight: bold;");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label val = new Label(initialValue);
        val.setStyle("-fx-font-size: 12px; -fx-text-fill: #0f172a; -fx-font-weight: bold;");
        
        row.getChildren().addAll(lbl, spacer, val);
        parent.getChildren().add(row);
        return val;
    }

    /**
     * Start live header calendar time/date clock thread.
     */
    private void startClock() {
        clockTimeline = new Timeline(new KeyFrame(Duration.ZERO, e -> {
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEE MMM dd, yyyy   hh:mm:ss a");
            lblDateTime.setText(now.format(formatter));
        }), new KeyFrame(Duration.seconds(1)));
        clockTimeline.setCycleCount(Animation.INDEFINITE);
        clockTimeline.play();
    }

    /**
     * Pushes live database metrics to the UI components.
     */
    public void renderStats(DashboardStats stats, List<Patient> recentPatients) {
        // Stats Cards
        lblValTotalWaiting.setText(String.format("%02d", stats.getTotalWaiting()));
        lblValCriticalCases.setText(String.format("%02d", stats.getCriticalWaiting()));
        lblValInTreatment.setText(String.format("%02d", stats.getInTreatment()));
        lblValCompletedToday.setText(String.format("%02d", stats.getCompletedToday()));

        // Table
        recentPatientsData.setAll(recentPatients);

        // Progress Bars (Severity Breakdown)
        int total = stats.getTotalWaiting();
        if (total > 0) {
            progressCritical.setProgress((double) stats.getCriticalCount() / total);
            progressUrgent.setProgress((double) stats.getUrgentCount() / total);
            progressModerate.setProgress((double) stats.getModerateCount() / total);
            progressLow.setProgress((double) stats.getLowCount() / total);
        } else {
            progressCritical.setProgress(0.0);
            progressUrgent.setProgress(0.0);
            progressModerate.setProgress(0.0);
            progressLow.setProgress(0.0);
        }

        lblCountCritical.setText(String.valueOf(stats.getCriticalCount()));
        lblCountUrgent.setText(String.valueOf(stats.getUrgentCount()));
        lblCountModerate.setText(String.valueOf(stats.getModerateCount()));
        lblCountLow.setText(String.valueOf(stats.getLowCount()));

        // Alerts Panel
        alertCard.getStyleClass().removeAll("alert-card-danger", "alert-card-normal");
        lblAlertTitle.getStyleClass().removeAll("alert-title-danger", "alert-title-normal");
        lblAlertDesc.getStyleClass().removeAll("alert-desc-danger", "alert-desc-normal");

        if (stats.getCriticalWaiting() > 0) {
            alertCard.getStyleClass().add("alert-card-danger");
            lblAlertTitle.getStyleClass().add("alert-title-danger");
            lblAlertTitle.setText("CRITICAL TRIAGE ALERT");
            lblAlertDesc.getStyleClass().add("alert-desc-danger");
            lblAlertDesc.setText(stats.getCriticalWaiting() + " critical patient(s) waiting. Immediate care required!");
        } else {
            alertCard.getStyleClass().add("alert-card-normal");
            lblAlertTitle.getStyleClass().add("alert-title-normal");
            lblAlertTitle.setText("Priority Attention Status");
            lblAlertDesc.getStyleClass().add("alert-desc-normal");
            lblAlertDesc.setText("No critical cases currently waiting in queue.");
        }

        // Monitoring row updates
        lblMonitorWaitingCount.setText(String.valueOf(stats.getTotalWaiting()));
        lblMonitorLastPatient.setText(stats.getLastPatientName());
    }

    /**
     * Stops run loop animations.
     */
    public void stopAnimations() {
        if (miniEcg != null) {
            miniEcg.stop();
        }
        if (clockTimeline != null) {
            clockTimeline.stop();
        }
    }

    // Getters for Buttons
    public Button getLogoutButton() { return btnLogout; }
    public Button getRegisterPatientButton() { return btnRegisterPatient; }
    public Button getEmergencyQueueButton() { return btnEmergencyQueue; }
    public Button getPatientRecordsButton() { return btnPatientRecords; }
    public Button getTreatmentButton() { return btnTreatment; }
    public Button getReportsButton() { return btnReports; }

    /**
     * Small ECG monitor widget canvas.
     */
    private static class MiniEcgCanvas extends Canvas {
        private final AnimationTimer timer;
        private double offset = 0;
        private final double cycleWidth = 140.0; // Distance between heartbeats

        public MiniEcgCanvas(double width, double height) {
            super(width, height);
            timer = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    drawECG();
                }
            };
        }

        public void start() { timer.start(); }
        public void stop() { timer.stop(); }

        private void drawECG() {
            GraphicsContext gc = getGraphicsContext2D();
            double w = getWidth();
            double h = getHeight();
            double baseline = h / 2.0;

            gc.setFill(Color.web("#091026"));
            gc.fillRect(0, 0, w, h);

            // Faint grid
            gc.setStroke(Color.web("#1e293b", 0.2));
            gc.setLineWidth(0.5);
            for (double x = 0; x < w; x += 10) {
                gc.strokeLine(x, 0, x, h);
            }
            for (double y = 0; y < h; y += 10) {
                gc.strokeLine(0, y, w, y);
            }

            // Path
            gc.setStroke(Color.web("#22c55e"));
            gc.setLineWidth(1.5);
            gc.beginPath();
            
            boolean first = true;
            for (double x = 0; x < w; x += 1.5) {
                double ecgVal = getEcgVal(x + offset);
                double y = baseline + ecgVal;
                if (first) {
                    gc.moveTo(x, y);
                    first = false;
                } else {
                    gc.lineTo(x, y);
                }
            }
            gc.stroke();
            offset += 1.0;
        }

        private double getEcgVal(double x) {
            double phase = (x % cycleWidth) / cycleWidth;
            if (phase < 0.1) return 0;
            else if (phase < 0.15) {
                double p = (phase - 0.1) / 0.05;
                return -Math.sin(p * Math.PI) * 1.5;
            } else if (phase < 0.18) return 0;
            else if (phase < 0.20) {
                double q = (phase - 0.18) / 0.02;
                return q * 2.5;
            } else if (phase < 0.23) {
                double r = (phase - 0.20) / 0.03;
                return -15 * r + 2.5; // Upward spike
            } else if (phase < 0.26) {
                double s = (phase - 0.23) / 0.03;
                return 17 * s - 12.5; // Downward dip
            } else if (phase < 0.28) {
                double rt = (phase - 0.26) / 0.02;
                return -4.5 * (1 - rt);
            } else if (phase < 0.35) return 0;
            else if (phase < 0.45) {
                double t = (phase - 0.35) / 0.10;
                return -Math.sin(t * Math.PI) * 3;
            }
            return 0;
        }
    }
}
