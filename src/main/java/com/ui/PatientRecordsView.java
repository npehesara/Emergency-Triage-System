package com.ui;

import com.model.Patient;
import com.model.Staff;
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
 * JavaFX View for the Patient Records Archive.
 * Allows searching by name or ID, filtering by status and severity,
 * and viewing complete vital signs and clinical logs for any admission.
 */
public class PatientRecordsView extends BorderPane {

    private final Staff loggedInStaff;
    private final ObservableList<Patient> recordsData = FXCollections.observableArrayList();

    private static final String MEDICAL_CROSS_PATH = "M9 3h6v6h6v6h-6v6H9v-6H3V9h6Z";

    // Filter Controls
    private TextField txtSearch;
    private ComboBox<String> cbStatus;
    private ComboBox<String> cbSeverity;
    private Button btnSearch;

    // Table
    private TableView<Patient> tableRecords;
    private Button btnViewDetails;

    public PatientRecordsView(Staff loggedInStaff) {
        this.loggedInStaff = loggedInStaff;

        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        buildTopBar();
        buildContent();
        this.setLeft(SidebarHelper.createSidebar(loggedInStaff, "Records"));
    }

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
        Label lblSubtitle = new Label("|   Patient Records Archive");
        lblSubtitle.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(lblTitle, lblSubtitle);

        header.getChildren().addAll(medicalLogo, titleBox);
        this.setTop(header);
    }

    private void buildContent() {
        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.getStyleClass().add("queue-layout-container");

        // 1. Search Filters Panel
        HBox filterCard = new HBox(15);
        filterCard.getStyleClass().add("section-card");
        filterCard.setAlignment(Pos.CENTER_LEFT);
        filterCard.setPadding(new Insets(15));

        txtSearch = new TextField();
        txtSearch.setPromptText("Search by Patient ID or Name...");
        txtSearch.setPrefWidth(250);

        cbStatus = new ComboBox<>(FXCollections.observableArrayList("All", "Waiting", "In Treatment", "Completed"));
        cbStatus.setValue("All");
        cbStatus.setPrefWidth(120);

        cbSeverity = new ComboBox<>(FXCollections.observableArrayList("All", "Critical", "Urgent", "Moderate", "Low"));
        cbSeverity.setValue("All");
        cbSeverity.setPrefWidth(120);

        btnSearch = new Button("Search");
        btnSearch.getStyleClass().add("btn-primary");
        btnSearch.setPrefWidth(100);

        filterCard.getChildren().addAll(
            new Label("Search:"), txtSearch,
            new Label("Status:"), cbStatus,
            new Label("Severity:"), cbSeverity,
            btnSearch
        );

        // 2. Table
        tableRecords = new TableView<>(recordsData);
        tableRecords.setPrefHeight(450);

        TableColumn<Patient, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colId.setPrefWidth(45);

        TableColumn<Patient, String> colName = new TableColumn<>("Patient Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(140);

        TableColumn<Patient, Integer> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colAge.setPrefWidth(45);

        TableColumn<Patient, String> colGender = new TableColumn<>("Gender");
        colGender.setCellValueFactory(new PropertyValueFactory<>("gender"));
        colGender.setPrefWidth(60);

        TableColumn<Patient, String> colComplaint = new TableColumn<>("Complaint / Symptoms");
        colComplaint.setCellValueFactory(new PropertyValueFactory<>("emergencyType"));
        colComplaint.setPrefWidth(180);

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

        TableColumn<Patient, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(90);
        colStatus.setCellFactory(column -> new TableCell<Patient, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label badge = new Label(item.toUpperCase());
                    badge.setStyle("-fx-background-radius: 4px; -fx-padding: 3px 6px; -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10px;");
                    if (item.equalsIgnoreCase("Waiting")) {
                        badge.setStyle(badge.getStyle() + "-fx-background-color: #3b82f6;");
                    } else if (item.equalsIgnoreCase("In Treatment")) {
                        badge.setStyle(badge.getStyle() + "-fx-background-color: #f97316;");
                    } else {
                        badge.setStyle(badge.getStyle() + "-fx-background-color: #10b981;");
                    }
                    setGraphic(badge);
                }
            }
        });

        TableColumn<Patient, Object> colTime = new TableColumn<>("Registered At");
        colTime.setCellValueFactory(new PropertyValueFactory<>("registeredAt"));
        colTime.setPrefWidth(130);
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

        tableRecords.getColumns().addAll(colId, colName, colAge, colGender, colComplaint, colSeverity, colScore, colStatus, colTime);

        // 3. Actions Row
        HBox actionsRow = new HBox(15);
        actionsRow.setAlignment(Pos.CENTER_RIGHT);
        
        btnViewDetails = new Button("VIEW CLINICAL DETAILS");
        btnViewDetails.getStyleClass().add("btn-action-primary");
        btnViewDetails.setDisable(true);
        btnViewDetails.setPrefWidth(200);

        actionsRow.getChildren().add(btnViewDetails);

        mainContainer.getChildren().addAll(filterCard, tableRecords, actionsRow);
        this.setCenter(mainContainer);
    }

    public void renderRecords(List<Patient> list) {
        recordsData.setAll(list);
        tableRecords.refresh();
    }

    // Getters for Controllers
    public TextField getTxtSearch() { return txtSearch; }
    public ComboBox<String> getCbStatus() { return cbStatus; }
    public ComboBox<String> getCbSeverity() { return cbSeverity; }
    public Button getBtnSearch() { return btnSearch; }
    public TableView<Patient> getTableRecords() { return tableRecords; }
    public Button getBtnViewDetails() { return btnViewDetails; }
}
