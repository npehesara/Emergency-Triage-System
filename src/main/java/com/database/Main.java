package com.database;

import com.ui.MainApp;
import javafx.application.Application;

public class Main {

    public static void main(String[] args) {

        System.out.println("Starting Emergency Triage System...");

        // Asynchronously check database connection on startup to avoid blocking GUI launch
        new Thread(DatabaseConnection::testConnection).start();

        // Launch JavaFX Application
        Application.launch(MainApp.class, args);
    }
}