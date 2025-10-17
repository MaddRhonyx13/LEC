package com.example.tumisanglecapp;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class LECApp extends Application {
    @Override
    public void start(Stage stage){
        DatabaseHelper.testConnection();
        DatabaseHelper.initializeDB();

        setupSessionMonitoring();

        stage.setTitle("Lesotho Electricity Company Billing System");
        Scene loginScene = LoginScene.create(stage);

        loginScene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());

        stage.setScene(loginScene);
        stage.show();
    }

    private void setupSessionMonitoring() {
        System.out.println("=== LEC Session Monitoring Started ===");
        System.out.println("Session log file: session_log.txt");
        System.out.println("Database: lec.db");
        System.out.println("=====================================");
    }

    public static void main(String[] args){
        launch(args);
    }
}