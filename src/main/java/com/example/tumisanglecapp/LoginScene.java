package com.example.tumisanglecapp;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class LoginScene {
    public static Scene create(Stage stage) {
        UserManager userManager = new UserManager();
        userManager.loadUsersFromDatabase();

        ImageView logo = new ImageView();
        try {
            Image logoImage = new Image(LoginScene.class.getResourceAsStream("/logo.png"));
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

        Label user_label = new Label("Username: ");
        user_label.getStyleClass().add("login-label");
        TextField user_text = new TextField();
        user_text.getStyleClass().add("login-textfield");

        Label password_label = new Label("Password: ");
        password_label.getStyleClass().add("login-label");
        PasswordField password_text = new PasswordField();
        password_text.getStyleClass().add("login-textfield");

        Button login_button = new Button("Login");
        login_button.getStyleClass().add("login-button");

        Button register_button = new Button("Register");
        register_button.getStyleClass().add("register-button");

        Label status = new Label();
        status.getStyleClass().add("status-info");


        login_button.setOnAction(e -> {
            String username = user_text.getText().trim();
            String password = password_text.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                status.setText("Please enter both username and password");
                return;
            }

            User user = userManager.authenticate(username, password);
            if (user != null) {
                UserManager.setCurrentUser(user);
                status.setText("Login successful! Welcome " + user.getFullName());

                stage.setScene(DashboardScene.create(stage));
            } else {
                status.setText("Invalid username or password");
            }
        });

        register_button.setOnAction(e -> {
            stage.setScene(RegisterScene.create(stage));
        });

        HBox buttonBox = new HBox(10, login_button, register_button);
        buttonBox.setAlignment(Pos.CENTER);

        VBox loginForm = new VBox(10, user_label, user_text, password_label, password_text, buttonBox, status);
        loginForm.setStyle("-fx-padding: 20; -fx-alignment: center;");
        loginForm.getStyleClass().add("login-container");

        VBox mainContainer = new VBox(20, logoContainer, loginForm);
        mainContainer.setAlignment(Pos.CENTER);
        mainContainer.getStyleClass().add("main-container");

        Scene scene = new Scene(mainContainer, 400, 500);
        scene.getStylesheets().add(LoginScene.class.getResource("/style.css").toExternalForm());
        return scene;
    }
}
