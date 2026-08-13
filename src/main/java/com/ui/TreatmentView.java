package com.ui;

import com.model.Doctor;
import com.model.Patient;
import com.model.Staff;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/**
 * JavaFX View for the consultation and treatment module.
 * Displays patient profile details, vital signs history, and facilitates doctor assignment,
 * note entry, and treatment completion workflow.
 */
public class TreatmentView extends BorderPane {

    private final Staff loggedInStaff;
    private final Patient patient;
    private final ObservableList<Doctor> doctorsList = FXCollections.observableArrayList();

    private static final String MEDICAL_CROSS_PATH = "M9 3h6v6h6v6h-6v6H9v-6H3V9h6Z";

    // Patient Fields
    private Label lblPatientName;
    private Label lblPatientAgeGender;
    private Label lblPatientPhone;
    private Label lblPatientComplaint;
    private Label lblSeverityBadge;
    private Label lblPriorityScoreBadge;

    // Vital Signs Fields
    private Label lblHeartRate;
    private Label lblSpO2;
    private Label lblBP;
    private Label lblTemp;
    private Label lblRespRate;

    // Treatment Controls
    private ComboBox<Doctor> cbAssignDoctor;
    private Label lblDocSpecialization;
    private Label lblDocAvailability;
    private TextArea txtNotes;
    private Label lblStartTime;
    
    private Button btnSaveNotes;
    private Button btnCompleteTreatment;

    public TreatmentView(Staff loggedInStaff, Patient patient) {
        this.loggedInStaff = loggedInStaff;
        this.patient = patient;

        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        buildTopBar();
        buildContent();
        this.setLeft(SidebarHelper.createSidebar(loggedInStaff, "Queue")); // Mark queue active since we came from queue calling
    }

    private void buildTopBar() {
        HBox header = new HBox(20);
        header.getStyleClass().add("header-bar");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPrefHeight(65);

        SVGPath medicalLogo = new SVGPath();
        medicalLogo.setContent(MEDICAL_CROSS_PATH);
        medicalLogo.setFill(Color.web("#e63946"));

        VBox titleBox = new VBox(2);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        Label lblTitle = new Label("EMERGENCY TRIAGE SYSTEM");
        lblTitle.getStyleClass().add("header-title");
        Label lblSubtitle = new Label("|   Consultation & Treatment Console");
        lblSubtitle.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(lblTitle, lblSubtitle);

        header.getChildren().addAll(medicalLogo, titleBox);
        this.setTop(header);
    }

    private void buildContent() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.getStyleClass().add("queue-layout-container");

        GridPane splitGrid = new GridPane();
        splitGrid.setHgap(20);

        ColumnConstraints leftCol = new ColumnConstraints();
        leftCol.setPercentWidth(55);
        ColumnConstraints rightCol = new ColumnConstraints();
        rightCol.setPercentWidth(45);
        splitGrid.getColumnConstraints().addAll(leftCol, rightCol);

        // LEFT COLUMN (Patient Details & Doctor Assignment)
        VBox leftColumn = new VBox(20);

        // Demographics Card
        VBox cardPatientInfo = new VBox(12);
        cardPatientInfo.getStyleClass().add("section-card");
        Label lblPatientHeader = new Label("PATIENT PROFILE");
        lblPatientHeader.getStyleClass().add("section-card-title");

        lblPatientName = new Label(patient.getFullName());
        lblPatientName.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        lblPatientAgeGender = new Label("Age: " + patient.getAge() + " | Gender: " + patient.getGender());
        lblPatientAgeGender.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        
        lblPatientPhone = new Label("Phone: " + patient.getPhone());
        lblPatientPhone.setStyle("-fx-text-fill: #64748b;");

        lblPatientComplaint = new Label("Clinical Complaint: " + patient.getEmergencyType());
        lblPatientComplaint.setStyle("-fx-text-fill: #334155; -fx-font-style: italic;");
        lblPatientComplaint.setWrapText(true);

        HBox badgeRow = new HBox(12);
        badgeRow.setAlignment(Pos.CENTER_LEFT);
        lblSeverityBadge = new Label(patient.getEmergencySeverity().toUpperCase());
        lblSeverityBadge.getStyleClass().addAll("tag-badge");
        if (patient.getEmergencySeverity().equalsIgnoreCase("Critical")) lblSeverityBadge.getStyleClass().add("tag-badge-critical");
        else if (patient.getEmergencySeverity().equalsIgnoreCase("Urgent")) lblSeverityBadge.getStyleClass().add("tag-badge-urgent");
        else if (patient.getEmergencySeverity().equalsIgnoreCase("Moderate")) lblSeverityBadge.getStyleClass().add("tag-badge-moderate");
        else lblSeverityBadge.getStyleClass().add("tag-badge-low");

        lblPriorityScoreBadge = new Label("Score: " + patient.getPriorityScore());
        lblPriorityScoreBadge.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #e63946; -fx-font-weight: bold; -fx-padding: 4 8; -fx-background-radius: 4; -fx-border-color: #cbd5e1; -fx-border-width: 1; -fx-border-radius: 4;");
        badgeRow.getChildren().addAll(lblSeverityBadge, lblPriorityScoreBadge);

        cardPatientInfo.getChildren().addAll(lblPatientHeader, lblPatientName, lblPatientAgeGender, lblPatientPhone, lblPatientComplaint, badgeRow);

        // Vital Signs Card
        VBox cardVitals = new VBox(12);
        cardVitals.getStyleClass().add("section-card");
        Label lblVitalHeader = new Label("VITAL SIGNS");
        lblVitalHeader.getStyleClass().add("section-card-title");

        GridPane vitalsGrid = new GridPane();
        vitalsGrid.setHgap(15);
        vitalsGrid.setVgap(8);
        vitalsGrid.addRow(0, new Label("Heart Rate:"), new Label(patient.getHeartRate() + " BPM"), new Label("SpO2:"), new Label(patient.getSpO2() + "%"));
        vitalsGrid.addRow(1, new Label("Blood Pressure:"), new Label(patient.getSystolicBP() + "/" + patient.getDiastolicBP() + " mmHg"), new Label("Temperature:"), new Label(patient.getTemperature() + " °C"));
        vitalsGrid.addRow(2, new Label("Respiratory Rate:"), new Label(patient.getRespiratoryRate() + " breaths/min"));
        
        for (int i = 0; i < vitalsGrid.getChildren().size(); i += 2) {
            vitalsGrid.getChildren().get(i).setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        }

        cardVitals.getChildren().addAll(lblVitalHeader, vitalsGrid);

        // Doctor Assignment Card
        VBox cardDoctor = new VBox(12);
        cardDoctor.getStyleClass().add("section-card");
        Label lblDocHeader = new Label("PHYSICIAN ASSIGNMENT");
        lblDocHeader.getStyleClass().add("section-card-title");

        cbAssignDoctor = new ComboBox<>(doctorsList);
        cbAssignDoctor.setPromptText("Select Available Doctor...");
        cbAssignDoctor.setMaxWidth(Double.MAX_VALUE);

        lblDocSpecialization = new Label("Specialization: --");
        lblDocSpecialization.setStyle("-fx-text-fill: #475569; -fx-font-weight: bold;");

        lblDocAvailability = new Label("Status: --");
        lblDocAvailability.setStyle("-fx-text-fill: #64748b;");

        cardDoctor.getChildren().addAll(lblDocHeader, cbAssignDoctor, lblDocSpecialization, lblDocAvailability);

        leftColumn.getChildren().addAll(cardPatientInfo, cardVitals, cardDoctor);
        splitGrid.add(leftColumn, 0, 0);

        // RIGHT COLUMN (Treatment Notes, Start Time, Completion Buttons)
        VBox rightColumn = new VBox(20);

        VBox cardTreatmentNotes = new VBox(12);
        cardTreatmentNotes.getStyleClass().add("section-card");
        Label lblNotesHeader = new Label("TREATMENT SESSION & CONSULTATION LOGS");
        lblNotesHeader.getStyleClass().add("section-card-title");

        lblStartTime = new Label("Session Start Time: --");
        lblStartTime.setStyle("-fx-font-family: monospace; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        Label lblNotesLabel = new Label("Clinical Assessment & Notes:");
        lblNotesLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569; -fx-font-size: 12px;");

        txtNotes = new TextArea();
        txtNotes.setPromptText("Enter diagnosis, administered treatments, and prescription instructions here...");
        txtNotes.setPrefHeight(230);
        txtNotes.setWrapText(true);
        txtNotes.setStyle("-fx-font-family: sans-serif; -fx-font-size: 13px;");

        HBox buttonsBox = new HBox(15);
        buttonsBox.setAlignment(Pos.CENTER_RIGHT);

        btnSaveNotes = new Button("SAVE DRAFT");
        btnSaveNotes.getStyleClass().add("btn-secondary");
        btnSaveNotes.setPrefWidth(120);

        btnCompleteTreatment = new Button("COMPLETE TREATMENT");
        btnCompleteTreatment.getStyleClass().add("btn-action-primary");
        btnCompleteTreatment.setPrefWidth(200);

        buttonsBox.getChildren().addAll(btnSaveNotes, btnCompleteTreatment);

        cardTreatmentNotes.getChildren().addAll(lblNotesHeader, lblStartTime, lblNotesLabel, txtNotes, buttonsBox);
        rightColumn.getChildren().addAll(cardTreatmentNotes);

        splitGrid.add(rightColumn, 1, 0);

        mainContainer.getChildren().add(splitGrid);
        this.setCenter(mainContainer);
    }

    // Getters and Setters
    public ComboBox<Doctor> getCbAssignDoctor() { return cbAssignDoctor; }
    public Label getLblDocSpecialization() { return lblDocSpecialization; }
    public Label getLblDocAvailability() { return lblDocAvailability; }
    public TextArea getTxtNotes() { return txtNotes; }
    public Label getLblStartTime() { return lblStartTime; }
    public Button getBtnSaveNotes() { return btnSaveNotes; }
    public Button getBtnCompleteTreatment() { return btnCompleteTreatment; }
    public ObservableList<Doctor> getDoctorsList() { return doctorsList; }
    public Patient getPatient() { return patient; }
}
