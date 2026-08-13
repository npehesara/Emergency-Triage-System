package com.ui;

import javafx.animation.Animation;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

/**
 * Main JavaFX View for the Emergency Triage login screen.
 * Implements a split pane layout with a high-end dashboard design,
 * green status indicators, custom SVG icons, and a live ECG pulse animation.
 */
public class LoginView extends HBox {

    // SVG Path Constants for Icons
    private static final String LOCK_ICON_PATH = "M12 2a5 5 0 0 0-5 5v3H6a2 2 0 0 0-2 2v6a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2v-6a2 2 0 0 0-2-2h-1V7a5 5 0 0 0-5-5zm-3 5a3 3 0 0 1 6 0v3H9V7zm3 6a1.5 1.5 0 1 1-1.5 1.5A1.5 1.5 0 0 1 12 13z";

    private static final String EYE_OPEN_PATH = "M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8zm11 5a5 5 0 1 0 0-10 5 5 0 0 0 0 10zm0-3a2 2 0 1 1 0-4 2 2 0 0 1 0 4z";

    private static final String EYE_SLASH_PATH = "M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24M1 1l22 22";

    private static final String MEDICAL_CROSS_PATH = "M9 3h6v6h6v6h-6v6H9v-6H3V9h6Z";

    // Form controls exposed to controller
    private final TextField txtUsername;
    private final PasswordField txtPasswordHidden;
    private final TextField txtPasswordVisible;
    private final Button btnLogin;
    private final Button btnTogglePassword;
    private final SVGPath eyeIcon;
    private final Label lblMessage;
    private final VBox messageContainer;

    // ECG Animation components
    private EcgCanvas ecgCanvas;

    public LoginView() {
        // Apply CSS stylesheet
        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        this.setFillHeight(true);

        // 1. LEFT PANE (Hospital Branding & Live Status)
        VBox leftPane = new VBox(30);
        leftPane.getStyleClass().add("left-pane");
        leftPane.setPrefWidth(380);
        leftPane.setMinWidth(380);
        leftPane.setMaxWidth(380);
        leftPane.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(leftPane, Priority.NEVER);

        // Medical Logo Layout
        HBox logoContainer = new HBox(12);
        logoContainer.setAlignment(Pos.CENTER_LEFT);
        SVGPath medicalLogo = new SVGPath();
        medicalLogo.setContent(MEDICAL_CROSS_PATH);
        medicalLogo.setFill(Color.web("#e63946")); // Hospital Red accent
        logoContainer.getChildren().add(medicalLogo);

        Label lblLogoText = new Label("SYSTEM MONITOR");
        lblLogoText.setStyle(
                "-fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-letter-spacing: 2px;");
        logoContainer.getChildren().add(lblLogoText);

        // Titles
        VBox titleContainer = new VBox(8);
        Label lblTitle = new Label("EMERGENCY TRIAGE");
        lblTitle.getStyleClass().add("title-text");
        lblTitle.setWrapText(true);

        Label lblSubTitle = new Label("Autonomous Medical Priority Management");
        lblSubTitle.getStyleClass().add("subtitle-text");
        lblSubTitle.setWrapText(true);
        titleContainer.getChildren().addAll(lblTitle, lblSubTitle);

        // Description
        Label lblDescription = new Label(
                "This secure clinical system utilizes a high-performance priority-queue engine to orchestrate urgent care and optimize patient throughput dynamically based on clinical acuity.");
        lblDescription.getStyleClass().add("description-text");
        lblDescription.setWrapText(true);

        // Live ECG Heartbeat Line Animation
        VBox ecgContainer = new VBox(10);
        Label lblEcgTitle = new Label("LIVE PATIENT FEED MONITORS");
        lblEcgTitle.setStyle(
                "-fx-text-fill: #85a5cc; -fx-font-weight: bold; -fx-font-size: 10px; -fx-letter-spacing: 1px;");

        ecgCanvas = new EcgCanvas(300, 100);
        ecgContainer.getChildren().addAll(lblEcgTitle, ecgCanvas);
        ecgCanvas.start();

        // System Online Indicator
        HBox statusBadge = new HBox(8);
        statusBadge.getStyleClass().add("status-badge");
        statusBadge.setAlignment(Pos.CENTER_LEFT);
        statusBadge.setMaxWidth(Region.USE_PREF_SIZE);

        Circle dot = new Circle(4, Color.web("#22c55e"));
        dot.getStyleClass().add("status-dot");

        // Green status dot pulsing animation
        FadeTransition pulse = new FadeTransition(Duration.seconds(1.2), dot);
        pulse.setFromValue(1.0);
        pulse.setToValue(0.2);
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
        pulse.play();

        Label lblStatus = new Label("SYSTEM ONLINE");
        lblStatus.getStyleClass().add("status-text");
        statusBadge.getChildren().addAll(dot, lblStatus);

        leftPane.getChildren().addAll(logoContainer, titleContainer, lblDescription, ecgContainer, statusBadge);

        // 2. RIGHT PANE (Secure Login Form Card)
        StackPane rightPane = new StackPane();
        rightPane.getStyleClass().add("right-pane");
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        VBox loginCard = new VBox(25);
        loginCard.getStyleClass().add("login-card");
        loginCard.setMaxWidth(420);
        loginCard.setMaxHeight(500);
        loginCard.setAlignment(Pos.TOP_LEFT);

        // Card Headers
        VBox cardHeader = new VBox(5);
        Label lblWelcome = new Label("Welcome Back");
        lblWelcome.getStyleClass().add("login-title");
        Label lblWelcomeSub = new Label("Sign in to continue");
        lblWelcomeSub.getStyleClass().add("login-subtitle");
        cardHeader.getChildren().addAll(lblWelcome, lblWelcomeSub);

        // Status/Error Message Box (collapsed initially)
        messageContainer = new VBox();
        messageContainer.setVisible(false);
        messageContainer.setManaged(false);
        lblMessage = new Label();
        lblMessage.setWrapText(true);
        messageContainer.getChildren().add(lblMessage);

        // Form Fields
        VBox fieldsBox = new VBox(20);

        // Username Field
        VBox userFieldBox = new VBox(8);
        Label lblUser = new Label("USERNAME");
        lblUser.getStyleClass().add("input-label");
        txtUsername = new TextField();
        txtUsername.setPromptText("Enter your username");
        userFieldBox.getChildren().addAll(lblUser, txtUsername);

        // Password Field with Show/Hide Toggle Overlay
        VBox passFieldBox = new VBox(8);
        Label lblPass = new Label("PASSWORD");
        lblPass.getStyleClass().add("input-label");

        StackPane passStack = new StackPane();

        txtPasswordHidden = new PasswordField();
        txtPasswordHidden.setPromptText("Enter your password");

        txtPasswordVisible = new TextField();
        txtPasswordVisible.setPromptText("Enter your password");
        txtPasswordVisible.setVisible(false);

        // Toggle button inside the input field (aligned right)
        btnTogglePassword = new Button();
        btnTogglePassword.getStyleClass().add("btn-icon");
        eyeIcon = new SVGPath();
        eyeIcon.setContent(EYE_OPEN_PATH);
        eyeIcon.setFill(Color.web("#64748b"));
        btnTogglePassword.setGraphic(eyeIcon);

        // Add spacing inside the text fields so the text doesn't overlap the eye icon
        txtPasswordHidden.setPadding(new Insets(10, 40, 10, 12));
        txtPasswordVisible.setPadding(new Insets(10, 40, 10, 12));

        passStack.getChildren().addAll(txtPasswordHidden, txtPasswordVisible, btnTogglePassword);
        StackPane.setAlignment(btnTogglePassword, Pos.CENTER_RIGHT);
        StackPane.setMargin(btnTogglePassword, new Insets(0, 12, 0, 0));

        passFieldBox.getChildren().addAll(lblPass, passStack);

        fieldsBox.getChildren().addAll(userFieldBox, passFieldBox);

        // Actions
        btnLogin = new Button("LOG IN");
        btnLogin.getStyleClass().add("btn-primary");
        btnLogin.setMaxWidth(Double.MAX_VALUE);

        // Secure Badge
        HBox secureBadge = new HBox(6);
        secureBadge.setAlignment(Pos.CENTER);
        SVGPath lockIcon = new SVGPath();
        lockIcon.setContent(LOCK_ICON_PATH);
        lockIcon.setFill(Color.web("#64748b"));
        lockIcon.setScaleX(0.7);
        lockIcon.setScaleY(0.7);
        Label lblSecure = new Label("SECURE STAFF ACCESS");
        lblSecure.getStyleClass().add("secure-badge");
        secureBadge.getChildren().addAll(lockIcon, lblSecure);

        loginCard.getChildren().addAll(cardHeader, messageContainer, fieldsBox, btnLogin, secureBadge);
        rightPane.getChildren().add(loginCard);

        // Assemble Left and Right Panes
        this.getChildren().addAll(leftPane, rightPane);

        // Bind visibility toggle event inside the View for visual state transitions
        btnTogglePassword.setOnAction(e -> togglePasswordVisibility());
    }

    /**
     * Toggles the password fields' visibility states and transfers caret position.
     */
    private void togglePasswordVisibility() {
        if (txtPasswordHidden.isVisible()) {
            txtPasswordVisible.setText(txtPasswordHidden.getText());
            txtPasswordHidden.setVisible(false);
            txtPasswordVisible.setVisible(true);
            txtPasswordVisible.requestFocus();
            if (!txtPasswordVisible.getText().isEmpty()) {
                txtPasswordVisible.positionCaret(txtPasswordVisible.getText().length());
            }
            eyeIcon.setContent(EYE_SLASH_PATH);
        } else {
            txtPasswordHidden.setText(txtPasswordVisible.getText());
            txtPasswordVisible.setVisible(false);
            txtPasswordHidden.setVisible(true);
            txtPasswordHidden.requestFocus();
            if (!txtPasswordHidden.getText().isEmpty()) {
                txtPasswordHidden.positionCaret(txtPasswordHidden.getText().length());
            }
            eyeIcon.setContent(EYE_OPEN_PATH);
        }
    }

    // Getters for form inputs and callbacks
    public String getUsername() {
        return txtUsername.getText().trim();
    }

    public String getPassword() {
        return txtPasswordHidden.isVisible() ? txtPasswordHidden.getText() : txtPasswordVisible.getText();
    }

    public Button getLoginButton() {
        return btnLogin;
    }

    /**
     * Display a message to the user.
     * 
     * @param message Text to display
     * @param isError If true, displays with an error style, otherwise displays with
     *                a success style
     */
    public void showMessage(String message, boolean isError) {
        messageContainer.getStyleClass().removeAll("error-container", "success-container");
        lblMessage.getStyleClass().removeAll("error-text", "success-text");

        if (isError) {
            messageContainer.getStyleClass().add("error-container");
            lblMessage.getStyleClass().add("error-text");
        } else {
            messageContainer.getStyleClass().add("success-container");
            lblMessage.getStyleClass().add("success-text");
        }

        lblMessage.setText(message);
        messageContainer.setVisible(true);
        messageContainer.setManaged(true);
    }

    public void clearMessage() {
        messageContainer.setVisible(false);
        messageContainer.setManaged(false);
        lblMessage.setText("");
    }

    /**
     * Cleans up running animations (call when closing the view).
     */
    public void stopAnimations() {
        if (ecgCanvas != null) {
            ecgCanvas.stop();
        }
    }

    /**
     * Custom Canvas class drawing a scrolling medical ECG Heartbeat line.
     */
    private static class EcgCanvas extends Canvas {
        private final AnimationTimer timer;
        private double timeOffset = 0.0;
        private final double cycleWidth = 180.0; // Distance between heartbeats

        public EcgCanvas(double width, double height) {
            super(width, height);

            timer = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    drawEcg();
                }
            };
        }

        public void start() {
            timer.start();
        }

        public void stop() {
            timer.stop();
        }

        private void drawEcg() {
            GraphicsContext gc = this.getGraphicsContext2D();
            double w = this.getWidth();
            double h = this.getHeight();
            double baseline = h / 2.0;

            // Clear Background
            gc.setFill(Color.web("#060e22"));
            gc.fillRect(0, 0, w, h);

            // Draw soft grid lines (faint cyan overlay)
            gc.setStroke(Color.web("#1e293b", 0.15));
            gc.setLineWidth(0.5);
            for (double x = 0; x < w; x += 15) {
                gc.strokeLine(x, 0, x, h);
            }
            for (double y = 0; y < h; y += 15) {
                gc.strokeLine(0, y, w, y);
            }

            // Draw ECG Path
            gc.setStroke(Color.web("#22c55e")); // Hospital Green line
            gc.setLineWidth(2.0);

            // Faint drop shadow effect inside canvas
            gc.save();
            gc.setStroke(Color.web("#22c55e", 0.8));
            gc.setLineWidth(2.5);

            gc.beginPath();
            boolean first = true;
            for (double x = 0; x < w; x += 1.5) {
                double ecgVal = getEcgValue(x + timeOffset);
                double y = baseline + ecgVal;

                if (first) {
                    gc.moveTo(x, y);
                    first = false;
                } else {
                    gc.lineTo(x, y);
                }
            }
            gc.stroke();
            gc.restore();

            // Advance the line scrolling speed
            timeOffset += 1.5;
        }

        /**
         * Mathematical formula representing the waveform of a heartbeat.
         * Combines baseline flatlines, P-wave, Q-dip, R-peak, S-dip, and T-wave.
         */
        private double getEcgValue(double x) {
            double phase = (x % cycleWidth) / cycleWidth; // 0 to 1

            if (phase < 0.1) {
                return 0; // Flat baseline
            } else if (phase < 0.15) {
                // P-Wave (Small positive bump)
                double p = (phase - 0.1) / 0.05;
                return -Math.sin(p * Math.PI) * 3;
            } else if (phase < 0.18) {
                return 0; // Flat baseline
            } else if (phase < 0.20) {
                // Q-Dip (Small negative notch)
                double q = (phase - 0.18) / 0.02;
                return q * 5;
            } else if (phase < 0.23) {
                // R-Peak (Large positive spike)
                double r = (phase - 0.20) / 0.03;
                return 5 - r * 30; // Goes high up (negative Y is up)
            } else if (phase < 0.26) {
                // S-Dip (Deep negative notch)
                double s = (phase - 0.23) / 0.03;
                return -25 + s * 33; // Dips below baseline, then rises
            } else if (phase < 0.28) {
                // Return to baseline
                double rt = (phase - 0.26) / 0.02;
                return 8 - rt * 8;
            } else if (phase < 0.35) {
                return 0; // Flat baseline
            } else if (phase < 0.45) {
                // T-Wave (Medium positive wave)
                double t = (phase - 0.35) / 0.10;
                return -Math.sin(t * Math.PI) * 6;
            } else {
                return 0; // Flat baseline
            }
        }
    }
}
