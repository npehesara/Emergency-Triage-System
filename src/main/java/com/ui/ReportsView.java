package com.ui;

import com.model.Patient;
import com.model.Staff;
import com.model.ReportsStats;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

/**
 * JavaFX View for Triage Reports & Operations Analytics.
 * Houses metrics summary cards, DatePickers, JavaFX PieCharts and BarCharts,
 * and a detailed patient logs TableView with CSV export functionality.
 */
public class ReportsView extends BorderPane {

    private final Staff loggedInStaff;
    private final ObservableList<Patient> reportTableData = FXCollections.observableArrayList();

    private static final String MEDICAL_CROSS_PATH = "M9 3h6v6h6v6h-6v6H9v-6H3V9h6Z";

    // Date Filters
    private ComboBox<String> cbTimeframe;
    private DatePicker dpStart;
    private DatePicker dpEnd;
    private Button btnRefresh;
    private Button btnExportCSV;

    // Summary Labels
    private Label lblValTotal;
    private Label lblValWaiting;
    private Label lblValTreatment;
    private Label lblValCompleted;
    private Label lblValAvgWait;
    private Label lblValCritical;
    private Label lblValUrgent;
    private Label lblValModerate;
    private Label lblValLow;

    // Charts
    private BarChart<String, Number> barChartSeverity;
    private PieChart pieChartStatus;
    private CategoryAxis xAxis;
    private NumberAxis yAxis;

    // Table
    private TableView<Patient> tableReports;

    public ReportsView(Staff loggedInStaff) {
        this.loggedInStaff = loggedInStaff;

        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        buildTopBar();
        buildContent();
        this.setLeft(SidebarHelper.createSidebar(loggedInStaff, "Reports"));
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
        Label lblSubtitle = new Label("|   Operations Reports & Analytics");
        lblSubtitle.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");
        titleBox.getChildren().addAll(lblTitle, lblSubtitle);

        header.getChildren().addAll(medicalLogo, titleBox);
        this.setTop(header);
    }

    private void buildContent() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent; -fx-padding: 0;");

        VBox mainContainer = new VBox(20);
        mainContainer.setPadding(new Insets(20));
        mainContainer.getStyleClass().add("queue-layout-container");

        // 1. Time Filters Bar
        HBox filterCard = new HBox(12);
        filterCard.getStyleClass().add("section-card");
        filterCard.setAlignment(Pos.CENTER_LEFT);

        cbTimeframe = new ComboBox<>(FXCollections.observableArrayList("Today", "Last 7 Days", "Last 30 Days", "Custom Range"));
        cbTimeframe.setValue("Today");
        cbTimeframe.setPrefWidth(130);

        dpStart = new DatePicker(LocalDate.now());
        dpStart.setPrefWidth(130);
        dpStart.setDisable(true); // Disable custom range unless selected

        dpEnd = new DatePicker(LocalDate.now());
        dpEnd.setPrefWidth(130);
        dpEnd.setDisable(true);

        btnRefresh = new Button("Apply Filters");
        btnRefresh.getStyleClass().add("btn-primary");
        btnRefresh.setPrefWidth(110);

        btnExportCSV = new Button("Export CSV");
        btnExportCSV.getStyleClass().add("btn-action-primary");
        btnExportCSV.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-weight: bold;"); // Green CSV button
        btnExportCSV.setPrefWidth(110);

        filterCard.getChildren().addAll(
            new Label("Timeframe:"), cbTimeframe,
            new Label("Start:"), dpStart,
            new Label("End:"), dpEnd,
            btnRefresh, btnExportCSV
        );

        // 2. Summary Cards Grid (2 rows of 4 cards)
        GridPane summaryGrid = new GridPane();
        summaryGrid.setHgap(15);
        summaryGrid.setVgap(15);
        
        for (int i = 0; i < 4; i++) {
            ColumnConstraints col = new ColumnConstraints();
            col.setPercentWidth(25);
            summaryGrid.getColumnConstraints().add(col);
        }

        lblValTotal = new Label("0");
        VBox cardTotal = createMetricCard("TOTAL PATIENTS", lblValTotal, "stat-card-waiting");
        
        lblValCompleted = new Label("0");
        VBox cardCompleted = createMetricCard("COMPLETED TRIAGES", lblValCompleted, "stat-card-completed");

        lblValAvgWait = new Label("0m");
        VBox cardAvgWait = createMetricCard("AVG WAITING TIME", lblValAvgWait, "stat-card-waiting");

        lblValWaiting = new Label("0");
        VBox cardWaiting = createMetricCard("CURRENTLY WAITING", lblValWaiting, "stat-card-treatment");
        lblValTreatment = new Label("0");

        lblValCritical = new Label("0");
        VBox cardCrit = createMetricCard("CRITICAL CASES", lblValCritical, "stat-card-critical");

        lblValUrgent = new Label("0");
        VBox cardUrg = createMetricCard("URGENT CASES", lblValUrgent, "stat-card-treatment");

        lblValModerate = new Label("0");
        VBox cardMod = createMetricCard("MODERATE CASES", lblValModerate, "stat-card-waiting");

        lblValLow = new Label("0");
        VBox cardLow = createMetricCard("LOW CASES", lblValLow, "stat-card-completed");

        summaryGrid.addRow(0, cardTotal, cardCompleted, cardAvgWait, cardWaiting);
        summaryGrid.addRow(1, cardCrit, cardUrg, cardMod, cardLow);

        // 3. Charts Area (Split)
        GridPane chartsGrid = new GridPane();
        chartsGrid.setHgap(20);
        
        ColumnConstraints chartCol1 = new ColumnConstraints();
        chartCol1.setPercentWidth(50);
        ColumnConstraints chartCol2 = new ColumnConstraints();
        chartCol2.setPercentWidth(50);
        chartsGrid.getColumnConstraints().addAll(chartCol1, chartCol2);

        // Severity BarChart
        xAxis = new CategoryAxis();
        yAxis = new NumberAxis();
        barChartSeverity = new BarChart<>(xAxis, yAxis);
        barChartSeverity.setTitle("Patients by Acuity Severity");
        barChartSeverity.setLegendVisible(false);
        barChartSeverity.setPrefHeight(250);
        VBox cardBarChart = new VBox(barChartSeverity);
        cardBarChart.getStyleClass().add("section-card");

        // Status PieChart
        pieChartStatus = new PieChart();
        pieChartStatus.setTitle("Patients by Admission Status");
        pieChartStatus.setPrefHeight(250);
        VBox cardPieChart = new VBox(pieChartStatus);
        cardPieChart.getStyleClass().add("section-card");

        chartsGrid.add(cardBarChart, 0, 0);
        chartsGrid.add(cardPieChart, 1, 0);

        // 4. Detailed Report Table
        VBox tableContainer = new VBox(10);
        tableContainer.getStyleClass().add("section-card");
        Label lblTableTitle = new Label("DETAILED TRIAGE FLOW LOGS");
        lblTableTitle.getStyleClass().add("section-card-title");

        tableReports = new TableView<>(reportTableData);
        tableReports.setPrefHeight(300);

        TableColumn<Patient, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colId.setPrefWidth(45);

        TableColumn<Patient, String> colName = new TableColumn<>("Patient Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colName.setPrefWidth(120);

        TableColumn<Patient, String> colSeverity = new TableColumn<>("Severity");
        colSeverity.setCellValueFactory(new PropertyValueFactory<>("emergencySeverity"));
        colSeverity.setPrefWidth(85);

        TableColumn<Patient, Integer> colScore = new TableColumn<>("Score");
        colScore.setCellValueFactory(new PropertyValueFactory<>("priorityScore"));
        colScore.setPrefWidth(50);
        colScore.setStyle("-fx-alignment: CENTER; -fx-font-weight: bold;");

        TableColumn<Patient, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(85);

        TableColumn<Patient, String> colDoctor = new TableColumn<>("Doctor Assigned");
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colDoctor.setPrefWidth(120);

        TableColumn<Patient, Object> colReg = new TableColumn<>("Registered At");
        colReg.setCellValueFactory(new PropertyValueFactory<>("registeredAt"));
        colReg.setPrefWidth(120);
        colReg.setCellFactory(column -> createTimeFormatter());

        TableColumn<Patient, Object> colStart = new TableColumn<>("Treatment Start");
        colStart.setCellValueFactory(new PropertyValueFactory<>("treatmentStartTime"));
        colStart.setPrefWidth(120);
        colStart.setCellFactory(column -> createTimeFormatter());

        TableColumn<Patient, Object> colEnd = new TableColumn<>("Treatment End");
        colEnd.setCellValueFactory(new PropertyValueFactory<>("treatmentEndTime"));
        colEnd.setPrefWidth(120);
        colEnd.setCellFactory(column -> createTimeFormatter());

        tableReports.getColumns().addAll(colId, colName, colSeverity, colScore, colStatus, colDoctor, colReg, colStart, colEnd);
        tableContainer.getChildren().addAll(lblTableTitle, tableReports);

        mainContainer.getChildren().addAll(filterCard, summaryGrid, chartsGrid, tableContainer);
        scrollPane.setContent(mainContainer);
        this.setCenter(scrollPane);
    }

    private VBox createMetricCard(String title, Label valLabel, String borderStyle) {
        VBox card = new VBox(2);
        card.getStyleClass().addAll("stat-card", borderStyle);
        card.setPadding(new Insets(10, 15, 10, 15));
        card.setMinHeight(80);

        Label lbl = new Label(title);
        lbl.getStyleClass().add("stat-title");
        lbl.setStyle("-fx-font-size: 10px;");

        valLabel.getStyleClass().add("stat-value");
        valLabel.setStyle("-fx-font-size: 24px; -fx-padding: 3 0;");

        card.getChildren().addAll(lbl, valLabel);
        return card;
    }

    private TableCell<Patient, Object> createTimeFormatter() {
        return new TableCell<Patient, Object>() {
            private final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            @Override
            protected void updateItem(Object item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText("--");
                } else {
                    setText(format.format((Date) item));
                }
            }
        };
    }

    /**
     * Renders stats card figures and charts using active database statistics.
     */
    public void renderReports(ReportsStats stats, List<Patient> list) {
        lblValTotal.setText(String.valueOf(stats.getTotalPatients()));
        lblValCompleted.setText(String.valueOf(stats.getCompletedCount()));
        lblValWaiting.setText(String.valueOf(stats.getWaitingCount()));
        lblValTreatment.setText(String.valueOf(stats.getTreatmentCount()));
        
        lblValCritical.setText(String.valueOf(stats.getCriticalCount()));
        lblValUrgent.setText(String.valueOf(stats.getUrgentCount()));
        lblValModerate.setText(String.valueOf(stats.getModerateCount()));
        lblValLow.setText(String.valueOf(stats.getLowCount()));

        // Average wait time rounding
        double wait = stats.getAverageWaitingTime();
        lblValAvgWait.setText(String.format("%.1fm", wait));

        // Render BarChart
        barChartSeverity.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.getData().add(new XYChart.Data<>("Critical", stats.getCriticalCount()));
        series.getData().add(new XYChart.Data<>("Urgent", stats.getUrgentCount()));
        series.getData().add(new XYChart.Data<>("Moderate", stats.getModerateCount()));
        series.getData().add(new XYChart.Data<>("Low", stats.getLowCount()));
        barChartSeverity.getData().add(series);

        // Render PieChart
        pieChartStatus.getData().clear();
        pieChartStatus.getData().addAll(
            new PieChart.Data("Waiting (" + stats.getWaitingCount() + ")", stats.getWaitingCount()),
            new PieChart.Data("In Treatment (" + stats.getTreatmentCount() + ")", stats.getTreatmentCount()),
            new PieChart.Data("Completed (" + stats.getCompletedCount() + ")", stats.getCompletedCount())
        );

        // Populate Table
        reportTableData.setAll(list);
        tableReports.refresh();
    }

    // Getters for Controllers
    public ComboBox<String> getCbTimeframe() { return cbTimeframe; }
    public DatePicker getDpStart() { return dpStart; }
    public DatePicker getDpEnd() { return dpEnd; }
    public Button getBtnRefresh() { return btnRefresh; }
    public Button getBtnExportCSV() { return btnExportCSV; }
    public TableView<Patient> getTableReports() { return tableReports; }
    public ObservableList<Patient> getReportTableData() { return reportTableData; }
}
