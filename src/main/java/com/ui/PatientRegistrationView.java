package com.ui;

import com.model.Staff;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * Programmatic JavaFX View representing the Patient Registration and Clinical Priority Preview dashboard.
 */
public class PatientRegistrationView extends BorderPane {

    private final Staff loggedInStaff;

    // SVG Medical Cross Path
    private static final String MEDICAL_CROSS_PATH = "M9 3h6v6h6v6h-6v6H9v-6H3V9h6Z";
    private static final String LOGOUT_ICON_PATH = "M16 17v-3H9v-4h7V7l5 5-5 5M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4v2H5v14h4v2z";

    // Form Fields
    private TextField txtFullName;
    private TextField txtAge;
    private ComboBox<String> cbGender;
    private TextField txtPhone;
    private TextField txtEmergencyType;
    private ComboBox<String> cbSeverity;
    
    // Vitals
    private TextField txtHeartRate;
    private TextField txtSpO2;
    private TextField txtSystolicBP;
    private TextField txtDiastolicBP;
    private TextField txtTemperature;
    private TextField txtRespiratoryRate;

    // Error Labels (Validation Feedback)
    private Label lblErrorName;
    private Label lblErrorAge;
    private Label lblErrorGender;
    private Label lblErrorPhone;
    private Label lblErrorType;
    private Label lblErrorSeverity;
    private Label lblErrorHeartRate;
    private Label lblErrorSpO2;
    private Label lblErrorBP;
    private Label lblErrorTemp;
    private Label lblErrorRespRate;

    // Control Buttons
    private Button btnRegister;
    private Button btnClear;
    private Button btnLogout;
    private Button btnBack;

    // Live Priority Preview Components
    private Label lblPreviewScore;
    private Label lblPreviewBadge;
    private Label lblValSeverity;
    private Label lblValVitals;
    private Label lblValAge;
    private Label lblValWaiting;
    private VBox scoreDisplayCard;

    public PatientRegistrationView(Staff loggedInStaff) {
        this.loggedInStaff = loggedInStaff;

        // Apply external styles
        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        buildTopBar();
        buildContent();
        this.setLeft(SidebarHelper.createSidebar(loggedInStaff, "Register"));
    }

    /**
     * Header bar containing clinical app name and logged-in user profile.
     */
    private void buildTopBar() {
        HBox header = new HBox(15);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPrefHeight(60);

        // Logo
        SVGPath medicalLogo = new SVGPath();
        medicalLogo.setContent(MEDICAL_CROSS_PATH);
        medicalLogo.setFill(Color.web("#e63946"));

        Label lblTitle = new Label("EMERGENCY TRIAGE SYSTEM");
        lblTitle.getStyleClass().add("header-title");

        Label lblSubtitle = new Label("|   Patient Intake Console");
        lblSubtitle.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // User info & Logout button
        HBox userBox = new HBox(15);
        userBox.setAlignment(Pos.CENTER_RIGHT);

        Label lblUser = new Label("Active Operator: " + loggedInStaff.getFullName() + " (" + loggedInStaff.getRole() + ")");
        lblUser.getStyleClass().add("header-staff-info");

        btnBack = new Button("BACK TO DASHBOARD");
        btnBack.getStyleClass().add("btn-secondary-outline");
        SVGPath backIcon = new SVGPath();
        backIcon.setContent("M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z");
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

        userBox.getChildren().addAll(lblUser, btnBack, btnLogout);

        header.getChildren().addAll(medicalLogo, lblTitle, lblSubtitle, spacer, userBox);
        this.setTop(header);
    }

    /**
     * Splits screen into registration forms (left scrollable) and live priority panel (right fixed).
     */
    private void buildContent() {
        GridPane rootGrid = new GridPane();
        rootGrid.getStyleClass().add("registration-container");
        rootGrid.setHgap(25);
        rootGrid.setVgap(25);

        // Form Area (Col 0, Scrollable VBox)
        VBox formContainer = new VBox(20);
        formContainer.setMinWidth(600);
        formContainer.setPrefWidth(650);

        // 1. Patient Info Card
        VBox cardPatient = new VBox(15);
        cardPatient.getStyleClass().add("section-card");
        Label lblPatientTitle = new Label("1. PATIENT DEMOGRAPHICS");
        lblPatientTitle.getStyleClass().add("section-card-title");

        GridPane gridPatient = new GridPane();
        gridPatient.getStyleClass().add("form-grid");

        // Full Name
        VBox nameBox = new VBox(5);
        Label lblName = new Label("FULL NAME");
        lblName.getStyleClass().add("input-label");
        txtFullName = new TextField();
        txtFullName.setPromptText("Enter patient's full name");
        lblErrorName = new Label();
        lblErrorName.getStyleClass().add("error-label");
        nameBox.getChildren().addAll(lblName, txtFullName, lblErrorName);
        gridPatient.add(nameBox, 0, 0, 2, 1);

        // Age
        VBox ageBox = new VBox(5);
        Label lblAge = new Label("AGE");
        lblAge.getStyleClass().add("input-label");
        txtAge = new TextField();
        txtAge.setPromptText("e.g. 35");
        lblErrorAge = new Label();
        lblErrorAge.getStyleClass().add("error-label");
        ageBox.getChildren().addAll(lblAge, txtAge, lblErrorAge);
        gridPatient.add(ageBox, 0, 1);

        // Gender
        VBox genderBox = new VBox(5);
        Label lblGender = new Label("GENDER");
        lblGender.getStyleClass().add("input-label");
        cbGender = new ComboBox<>(FXCollections.observableArrayList("Male", "Female", "Other"));
        cbGender.setPromptText("Select");
        cbGender.setMaxWidth(Double.MAX_VALUE);
        lblErrorGender = new Label();
        lblErrorGender.getStyleClass().add("error-label");
        genderBox.getChildren().addAll(lblGender, cbGender, lblErrorGender);
        gridPatient.add(genderBox, 1, 1);

        // Phone
        VBox phoneBox = new VBox(5);
        Label lblPhone = new Label("PHONE NUMBER");
        lblPhone.getStyleClass().add("input-label");
        txtPhone = new TextField();
        txtPhone.setPromptText("e.g. 555-0199");
        lblErrorPhone = new Label();
        lblErrorPhone.getStyleClass().add("error-label");
        phoneBox.getChildren().addAll(lblPhone, txtPhone, lblErrorPhone);
        gridPatient.add(phoneBox, 0, 2, 2, 1);

        cardPatient.getChildren().addAll(lblPatientTitle, gridPatient);

        // 2. Emergency Info Card
        VBox cardEmergency = new VBox(15);
        cardEmergency.getStyleClass().add("section-card");
        Label lblEmergencyTitle = new Label("2. INCIDENT & SEVERITY CATEGORY");
        lblEmergencyTitle.getStyleClass().add("section-card-title");

        GridPane gridEmergency = new GridPane();
        gridEmergency.getStyleClass().add("form-grid");

        // Emergency Type
        VBox typeBox = new VBox(5);
        Label lblType = new Label("EMERGENCY COMPLAINT / DIAGNOSIS");
        lblType.getStyleClass().add("input-label");
        txtEmergencyType = new TextField();
        txtEmergencyType.setPromptText("e.g. Acute chest pain, shortness of breath, fracture");
        lblErrorType = new Label();
        lblErrorType.getStyleClass().add("error-label");
        typeBox.getChildren().addAll(lblType, txtEmergencyType, lblErrorType);
        gridEmergency.add(typeBox, 0, 0, 2, 1);

        // Severity Choice
        VBox severityBox = new VBox(5);
        Label lblSeverity = new Label("CLINICAL ACUITY SEVERITY LEVEL");
        lblSeverity.getStyleClass().add("input-label");
        cbSeverity = new ComboBox<>(FXCollections.observableArrayList("Critical", "Urgent", "Moderate", "Low"));
        cbSeverity.setPromptText("Select acuity scale");
        cbSeverity.setMaxWidth(Double.MAX_VALUE);
        lblErrorSeverity = new Label();
        lblErrorSeverity.getStyleClass().add("error-label");
        severityBox.getChildren().addAll(lblSeverity, cbSeverity, lblErrorSeverity);
        gridEmergency.add(severityBox, 0, 1, 2, 1);

        cardEmergency.getChildren().addAll(lblEmergencyTitle, gridEmergency);

        // 3. Vital Signs Card
        VBox cardVitals = new VBox(15);
        cardVitals.getStyleClass().add("section-card");
        Label lblVitalsTitle = new Label("3. PATIENT VITAL SIGNS");
        lblVitalsTitle.getStyleClass().add("section-card-title");

        GridPane gridVitals = new GridPane();
        gridVitals.getStyleClass().add("form-grid");

        // Heart Rate
        VBox hrBox = new VBox(5);
        Label lblHR = new Label("HEART RATE (BPM)");
        lblHR.getStyleClass().add("input-label");
        txtHeartRate = new TextField();
        txtHeartRate.setPromptText("e.g. 75");
        lblErrorHeartRate = new Label();
        lblErrorHeartRate.getStyleClass().add("error-label");
        hrBox.getChildren().addAll(lblHR, txtHeartRate, lblErrorHeartRate);
        gridVitals.add(hrBox, 0, 0);

        // SpO2
        VBox spo2Box = new VBox(5);
        Label lblSpO2 = new Label("SPO2 (%)");
        lblSpO2.getStyleClass().add("input-label");
        txtSpO2 = new TextField();
        txtSpO2.setPromptText("e.g. 98");
        lblErrorSpO2 = new Label();
        lblErrorSpO2.getStyleClass().add("error-label");
        spo2Box.getChildren().addAll(lblSpO2, txtSpO2, lblErrorSpO2);
        gridVitals.add(spo2Box, 1, 0);

        // Systolic BP
        VBox sbpBox = new VBox(5);
        Label lblSBP = new Label("SYSTOLIC BLOOD PRESSURE (mmHg)");
        lblSBP.getStyleClass().add("input-label");
        txtSystolicBP = new TextField();
        txtSystolicBP.setPromptText("e.g. 120");
        lblErrorBP = new Label();
        lblErrorBP.getStyleClass().add("error-label");
        sbpBox.getChildren().addAll(lblSBP, txtSystolicBP, lblErrorBP);
        gridVitals.add(sbpBox, 0, 1);

        // Diastolic BP
        VBox dbpBox = new VBox(5);
        Label lblDBP = new Label("DIASTOLIC BLOOD PRESSURE (mmHg)");
        lblDBP.getStyleClass().add("input-label");
        txtDiastolicBP = new TextField();
        txtDiastolicBP.setPromptText("e.g. 80");
        dbpBox.getChildren().addAll(lblDBP, txtDiastolicBP);
        gridVitals.add(dbpBox, 1, 1);

        // Temperature
        VBox tempBox = new VBox(5);
        Label lblTemp = new Label("TEMPERATURE (°C)");
        lblTemp.getStyleClass().add("input-label");
        txtTemperature = new TextField();
        txtTemperature.setPromptText("e.g. 36.8");
        lblErrorTemp = new Label();
        lblErrorTemp.getStyleClass().add("error-label");
        tempBox.getChildren().addAll(lblTemp, txtTemperature, lblErrorTemp);
        gridVitals.add(tempBox, 0, 2);

        // Resp Rate
        VBox rrBox = new VBox(5);
        Label lblRR = new Label("RESPIRATORY RATE (BREATHS/MIN)");
        lblRR.getStyleClass().add("input-label");
        txtRespiratoryRate = new TextField();
        txtRespiratoryRate.setPromptText("e.g. 16");
        lblErrorRespRate = new Label();
        lblErrorRespRate.getStyleClass().add("error-label");
        rrBox.getChildren().addAll(lblRR, txtRespiratoryRate, lblErrorRespRate);
        gridVitals.add(rrBox, 1, 2);

        cardVitals.getChildren().addAll(lblVitalsTitle, gridVitals);

        // Actions HBox
        HBox actions = new HBox(15);
        actions.setAlignment(Pos.CENTER_RIGHT);
        btnClear = new Button("CLEAR FORM");
        btnClear.getStyleClass().add("btn-secondary");
        btnRegister = new Button("REGISTER PATIENT");
        btnRegister.getStyleClass().add("btn-success");
        actions.getChildren().addAll(btnClear, btnRegister);

        formContainer.getChildren().addAll(cardPatient, cardEmergency, cardVitals, actions);

        // Wrap Left side in a ScrollPane for resizability
        ScrollPane scrollForm = new ScrollPane(formContainer);
        scrollForm.setFitToWidth(true);
        scrollForm.getStyleClass().add("transparent-scroll");
        scrollForm.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");
        GridPane.setHgrow(scrollForm, Priority.ALWAYS);
        GridPane.setVgrow(scrollForm, Priority.ALWAYS);
        rootGrid.add(scrollForm, 0, 0);

        // 4. Priority Preview Card (Col 1, Fixed Right)
        VBox previewContainer = new VBox(25);
        previewContainer.getStyleClass().add("preview-card");
        previewContainer.setPrefWidth(355);
        previewContainer.setMinWidth(355);
        previewContainer.setMaxHeight(520);
        previewContainer.setAlignment(Pos.TOP_CENTER);
        GridPane.setVgrow(previewContainer, Priority.NEVER);

        Label lblPreviewTitle = new Label("LIVE TRIAGE PRIORITY PREVIEW");
        lblPreviewTitle.getStyleClass().add("preview-title");

        // Rounded Score Display Card
        scoreDisplayCard = new VBox(5);
        scoreDisplayCard.getStyleClass().addAll("score-display-card", "score-card-low");

        lblPreviewScore = new Label("00");
        lblPreviewScore.getStyleClass().addAll("preview-score-value", "score-text-low");

        Label lblScoreLabel = new Label("ESTIMATED PRIORITY SCORE");
        lblScoreLabel.getStyleClass().addAll("preview-score-label", "score-text-low");

        lblPreviewBadge = new Label("LOW PRIORITY");
        lblPreviewBadge.getStyleClass().addAll("preview-badge", "preview-badge-low");

        scoreDisplayCard.getChildren().addAll(lblPreviewScore, lblScoreLabel, lblPreviewBadge);

        // Score Breakdown Rows
        VBox breakdownBox = new VBox(10);
        breakdownBox.setPadding(new Insets(10, 0, 0, 0));

        lblValSeverity = createBreakdownRow(breakdownBox, "Emergency Severity Score", "0");
        lblValVitals = createBreakdownRow(breakdownBox, "Vital Instability Score", "0");
        lblValAge = createBreakdownRow(breakdownBox, "Age Risk Score", "0");
        lblValWaiting = createBreakdownRow(breakdownBox, "Waiting Time Score", "0");

        previewContainer.getChildren().addAll(lblPreviewTitle, scoreDisplayCard, breakdownBox);
        rootGrid.add(previewContainer, 1, 0);

        this.setCenter(rootGrid);
    }

    /**
     * Helper to create structured breakdown rows for Priority score factors.
     */
    private Label createBreakdownRow(VBox parent, String labelText, String initialValue) {
        HBox row = new HBox();
        row.getStyleClass().add("breakdown-row");
        
        Label lblLabel = new Label(labelText);
        lblLabel.getStyleClass().add("breakdown-label");
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label lblValue = new Label(initialValue);
        lblValue.getStyleClass().add("breakdown-value");
        
        row.getChildren().addAll(lblLabel, spacer, lblValue);
        parent.getChildren().add(row);
        
        return lblValue;
    }

    /**
     * Renders the dynamic Priority Preview panel states based on scores.
     */
    public void updatePreview(int priorityScore, String severity, int severityScore, int vitalScore, int ageScore) {
        lblPreviewScore.setText(String.format("%02d", priorityScore));
        lblValSeverity.setText(String.valueOf(severityScore));
        lblValVitals.setText(String.valueOf(vitalScore));
        lblValAge.setText(String.valueOf(ageScore));
        lblValWaiting.setText("0"); // On registration, waiting score is always 0.

        // Clear previous style classes
        scoreDisplayCard.getStyleClass().removeAll("score-card-low", "score-card-moderate", "score-card-urgent", "score-card-critical");
        lblPreviewScore.getStyleClass().removeAll("score-text-low", "score-text-moderate", "score-text-urgent", "score-text-critical");
        lblPreviewBadge.getStyleClass().removeAll("preview-badge-low", "preview-badge-moderate", "preview-badge-urgent", "preview-badge-critical");

        // Apply new style classes based on score brackets
        if (severity.equalsIgnoreCase("Critical") || priorityScore >= 70) {
            scoreDisplayCard.getStyleClass().add("score-card-critical");
            lblPreviewScore.getStyleClass().add("score-text-critical");
            lblPreviewBadge.getStyleClass().add("preview-badge-critical");
            lblPreviewBadge.setText("CRITICAL PRIORITY");
        } else if (severity.equalsIgnoreCase("Urgent") || priorityScore >= 45) {
            scoreDisplayCard.getStyleClass().add("score-card-urgent");
            lblPreviewScore.getStyleClass().add("score-text-urgent");
            lblPreviewBadge.getStyleClass().add("preview-badge-urgent");
            lblPreviewBadge.setText("URGENT PRIORITY");
        } else if (severity.equalsIgnoreCase("Moderate") || priorityScore >= 20) {
            scoreDisplayCard.getStyleClass().add("score-card-moderate");
            lblPreviewScore.getStyleClass().add("score-text-moderate");
            lblPreviewBadge.getStyleClass().add("preview-badge-moderate");
            lblPreviewBadge.setText("MODERATE PRIORITY");
        } else {
            scoreDisplayCard.getStyleClass().add("score-card-low");
            lblPreviewScore.getStyleClass().add("score-text-low");
            lblPreviewBadge.getStyleClass().add("preview-badge-low");
            lblPreviewBadge.setText("LOW PRIORITY");
        }
    }

    // Clear Form Fields and Error Messages
    public void clearFields() {
        txtFullName.clear();
        txtAge.clear();
        cbGender.getSelectionModel().clearSelection();
        txtPhone.clear();
        txtEmergencyType.clear();
        cbSeverity.getSelectionModel().clearSelection();
        txtHeartRate.clear();
        txtSpO2.clear();
        txtSystolicBP.clear();
        txtDiastolicBP.clear();
        txtTemperature.clear();
        txtRespiratoryRate.clear();

        clearErrorMessages();
    }

    public void clearErrorMessages() {
        lblErrorName.setText("");
        lblErrorAge.setText("");
        lblErrorGender.setText("");
        lblErrorPhone.setText("");
        lblErrorType.setText("");
        lblErrorSeverity.setText("");
        lblErrorHeartRate.setText("");
        lblErrorSpO2.setText("");
        lblErrorBP.setText("");
        lblErrorTemp.setText("");
        lblErrorRespRate.setText("");
    }

    // Getters for form values
    public String getFullName() { return txtFullName.getText().trim(); }
    public String getAgeString() { return txtAge.getText().trim(); }
    public String getGender() { return cbGender.getValue(); }
    public String getPhone() { return txtPhone.getText().trim(); }
    public String getEmergencyType() { return txtEmergencyType.getText().trim(); }
    public String getEmergencySeverity() { return cbSeverity.getValue(); }
    
    public String getHeartRateString() { return txtHeartRate.getText().trim(); }
    public String getSpO2String() { return txtSpO2.getText().trim(); }
    public String getSystolicBPString() { return txtSystolicBP.getText().trim(); }
    public String getDiastolicBPString() { return txtDiastolicBP.getText().trim(); }
    public String getTemperatureString() { return txtTemperature.getText().trim(); }
    public String getRespiratoryRateString() { return txtRespiratoryRate.getText().trim(); }

    // Setters for error messages
    public void setErrorName(String val) { lblErrorName.setText(val); }
    public void setErrorAge(String val) { lblErrorAge.setText(val); }
    public void setErrorGender(String val) { lblErrorGender.setText(val); }
    public void setErrorPhone(String val) { lblErrorPhone.setText(val); }
    public void setErrorType(String val) { lblErrorType.setText(val); }
    public void setErrorSeverity(String val) { lblErrorSeverity.setText(val); }
    
    public void setErrorHeartRate(String val) { lblErrorHeartRate.setText(val); }
    public void setErrorSpO2(String val) { lblErrorSpO2.setText(val); }
    public void setErrorBP(String val) { lblErrorBP.setText(val); }
    public void setErrorTemp(String val) { lblErrorTemp.setText(val); }
    public void setErrorRespRate(String val) { lblErrorRespRate.setText(val); }

    // Buttons getters
    public Button getRegisterButton() { return btnRegister; }
    public Button getClearButton() { return btnClear; }
    public Button getLogoutButton() { return btnLogout; }
    public Button getBackButton() { return btnBack; }

    // Fields getter for binding listeners in Controller
    public TextField getTxtFullName() { return txtFullName; }
    public TextField getTxtAge() { return txtAge; }
    public ComboBox<String> getCbGender() { return cbGender; }
    public TextField getTxtEmergencyType() { return txtEmergencyType; }
    public ComboBox<String> getCbSeverity() { return cbSeverity; }
    public TextField getTxtHeartRate() { return txtHeartRate; }
    public TextField getTxtSpO2() { return txtSpO2; }
    public TextField getTxtSystolicBP() { return txtSystolicBP; }
    public TextField getTxtDiastolicBP() { return txtDiastolicBP; }
    public TextField getTxtTemperature() { return txtTemperature; }
    public TextField getTxtRespiratoryRate() { return txtRespiratoryRate; }
}
