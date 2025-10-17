package com.example.tumisanglecapp;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.geometry.Pos;

public class RegisterScene {
    private static UserManager userManager = new UserManager();

    public static Scene create(Stage stage) {
        userManager.loadUsersFromDatabase();

        // Logo and title section (same as LoginScene)
        ImageView logo = new ImageView();
        try {
            Image logoImage = new Image(RegisterScene.class.getResourceAsStream("/logo.png"));
            logo.setImage(logoImage);
            logo.setFitHeight(80);
            logo.setFitWidth(220);
            logo.setPreserveRatio(true);
        } catch (Exception e) {
            System.out.println("Logo not found, using text title instead");
        }

        Label appTitle = new Label("Lesotho Electricity Company");
        appTitle.getStyleClass().add("login-logo-title");

        Label appSubtitle = new Label("Billing System");
        appSubtitle.getStyleClass().add("login-logo-subtitle");

        VBox logoContainer = new VBox(5, logo, appTitle, appSubtitle);
        logoContainer.getStyleClass().add("logo-container");
        logoContainer.setAlignment(Pos.CENTER);

        Label title = new Label("Create New Account");
        title.getStyleClass().add("login-title");

        Label fullNameLabel = new Label("Full Name: ");
        fullNameLabel.getStyleClass().add("login-label");
        TextField fullNameField = new TextField();
        fullNameField.getStyleClass().add("login-textfield");

        Label emailLabel = new Label("Email: ");
        emailLabel.getStyleClass().add("login-label");
        TextField emailField = new TextField();
        emailField.getStyleClass().add("login-textfield");

        Label usernameLabel = new Label("Username: ");
        usernameLabel.getStyleClass().add("login-label");
        TextField usernameField = new TextField();
        usernameField.getStyleClass().add("login-textfield");

        Label passwordLabel = new Label("Password: ");
        passwordLabel.getStyleClass().add("login-label");
        PasswordField passwordField = new PasswordField();
        passwordField.getStyleClass().add("login-textfield");

        Label confirmPasswordLabel = new Label("Confirm Password: ");
        confirmPasswordLabel.getStyleClass().add("login-label");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.getStyleClass().add("login-textfield");

        Label roleLabel = new Label("Role: ");
        roleLabel.getStyleClass().add("login-label");
        ComboBox<String> roleComboBox = new ComboBox<>();
        roleComboBox.getItems().addAll("Cashier", "Reader");
        roleComboBox.setValue("Cashier");
        roleComboBox.getStyleClass().add("login-combobox");

        Button registerButton = new Button("Register");
        registerButton.getStyleClass().add("register-button");

        Button backButton = new Button("Back to Login");
        backButton.getStyleClass().add("login-button");

        Label status = new Label();
        status.getStyleClass().add("status-info");

        registerButton.setOnAction(e -> {
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            String role = roleComboBox.getValue();

            if (fullName.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                status.setText("All fields are required");
                return;
            }

            if (!password.equals(confirmPassword)) {
                status.setText("Passwords do not match");
                return;
            }

            if (password.length() < 4) {
                status.setText("Password must be at least 4 characters");
                return;
            }

            if (userManager.usernameExists(username)) {
                status.setText("Username already exists");
                return;
            }

            User newUser = new User(username, password, role, fullName, email);
            boolean success = userManager.registerUser(newUser);

            if (success) {
                status.setText("Registration successful! Please login.");
                fullNameField.clear();
                emailField.clear();
                usernameField.clear();
                passwordField.clear();
                confirmPasswordField.clear();
            } else {
                status.setText("Registration failed. Please try again.");
            }
        });

        backButton.setOnAction(e -> {
            stage.setScene(LoginScene.create(stage));
        });

        HBox buttonBox = new HBox(10, registerButton, backButton);
        buttonBox.setAlignment(Pos.CENTER);

        VBox registerForm = new VBox(10, title, fullNameLabel, fullNameField, emailLabel, emailField,
                usernameLabel, usernameField, passwordLabel, passwordField,
                confirmPasswordLabel, confirmPasswordField, roleLabel, roleComboBox,
                buttonBox, status);
        registerForm.setStyle("-fx-padding: 20; -fx-alignment: center;");
        registerForm.getStyleClass().add("login-container");

        VBox mainContainer = new VBox(20, logoContainer, registerForm);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getStyleClass().add("main-container");

        Scene scene = new Scene(mainContainer, 400, 900);
        scene.getStylesheets().add(RegisterScene.class.getResource("/style.css").toExternalForm());
        return scene;
    }
}
