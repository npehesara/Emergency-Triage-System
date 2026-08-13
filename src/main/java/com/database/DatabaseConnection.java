package com.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:sqlserver://DESKTOP-D3ETNBK:1433;" +
                    "databaseName=EmergencyTriageDB;" +
                    "encrypt=true;" +
                    "trustServerCertificate=true";

    private static final String USERNAME = "triage_app";

    private static final String PASSWORD = "navod@123";


    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                URL,
                USERNAME,
                PASSWORD
        );
    }


    public static void testConnection() {

        try (Connection connection = getConnection()) {

            System.out.println("=================================");
            System.out.println("Database connected successfully!");
            System.out.println("Database: EmergencyTriageDB");
            System.out.println("User: triage_app");
            System.out.println("=================================");

            initializeTables();

        } catch (SQLException e) {

            System.out.println("Database connection failed!");

            e.printStackTrace();
        }
    }

    /**
     * Verifies and initializes Doctor and Treatment schema tables if they do not exist.
     */
    private static void initializeTables() {
        try (Connection conn = getConnection()) {
            boolean doctorExists = tableExists(conn, "Doctor");
            boolean treatmentExists = tableExists(conn, "Treatment");

            try (java.sql.Statement stmt = conn.createStatement()) {
                if (!doctorExists) {
                    // Create Doctor Table and insert default physicians
                    String createDoctor =
                        "CREATE TABLE Doctor ( " +
                        "    DoctorID INT IDENTITY(1,1) PRIMARY KEY, " +
                        "    FullName VARCHAR(100) NOT NULL, " +
                        "    Specialization VARCHAR(100) NOT NULL, " +
                        "    Availability VARCHAR(50) DEFAULT 'Available' " +
                        "); " +
                        "INSERT INTO Doctor (FullName, Specialization, Availability) VALUES " +
                        "('Dr. Robert Chen', 'Emergency Medicine', 'Available'), " +
                        "('Dr. Fiona Gallagher', 'Trauma Surgery', 'Available'), " +
                        "('Dr. Marcus Vance', 'Cardiology', 'Available'), " +
                        "('Dr. Priya Patel', 'Pediatrics', 'Available');";
                    stmt.executeUpdate(createDoctor);
                    System.out.println("Doctor table created and pre-populated.");
                }

                if (!treatmentExists) {
                    // Create Treatment Table
                    String createTreatment =
                        "CREATE TABLE Treatment ( " +
                        "    TreatmentID INT IDENTITY(1,1) PRIMARY KEY, " +
                        "    PatientID INT UNIQUE NOT NULL, " +
                        "    DoctorID INT NOT NULL, " +
                        "    TreatmentNotes VARCHAR(MAX) NOT NULL, " +
                        "    StartTime DATETIME DEFAULT GETDATE(), " +
                        "    EndTime DATETIME NULL, " +
                        "    TreatmentStatus VARCHAR(50) DEFAULT 'In Treatment', " +
                        "    FOREIGN KEY (PatientID) REFERENCES Patient(PatientID), " +
                        "    FOREIGN KEY (DoctorID) REFERENCES Doctor(DoctorID) " +
                        ");";
                    stmt.executeUpdate(createTreatment);
                    System.out.println("Treatment table created.");
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to initialize Doctor/Treatment tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static boolean tableExists(Connection conn, String tableName) throws SQLException {
        try (java.sql.ResultSet rs = conn.getMetaData().getTables(null, null, tableName, null)) {
            return rs.next();
        }
    }
}