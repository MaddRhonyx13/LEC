package com.example.tumisanglecapp;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class UserManagementScene {
    private static UserManager userManager = new UserManager();

    public static Scene create(Stage stage) {
        userManager.loadUsersFromDatabase();

        Label title = new Label("User Management");
        title.getStyleClass().add("header-title-section");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setPrefWidth(120);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setPrefWidth(120);

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Full Name");
        fullNameField.setPrefWidth(150);

        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        emailField.setPrefWidth(150);

        ComboBox<String> roleComboBox = new ComboBox<>();
        roleComboBox.getItems().addAll("Admin", "Cashier", "Reader");
        roleComboBox.setValue("Cashier");
        roleComboBox.setPrefWidth(100);

        Button addBtn = new Button("Add User");
        addBtn.getStyleClass().add("btn-success");

        Button updateBtn = new Button("Update User");
        updateBtn.getStyleClass().add("btn-primary");

        Button deleteBtn = new Button("Delete User");
        deleteBtn.getStyleClass().add("btn-danger");

        Button backBtn = new Button("Back to Dashboard");
        backBtn.getStyleClass().add("btn-secondary");

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("btn-warning");

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");

        TableView<User> userTable = new TableView<>();
        userTable.setItems(userManager.getUsers());

        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        usernameCol.setPrefWidth(120);

        TableColumn<User, String> fullNameCol = new TableColumn<>("Full Name");
        fullNameCol.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        fullNameCol.setPrefWidth(150);

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(150);

        TableColumn<User, String> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("role"));
        roleCol.setPrefWidth(100);

        userTable.getColumns().addAll(usernameCol, fullNameCol, emailCol, roleCol);

        addBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();
            String fullName = fullNameField.getText().trim();
            String email = emailField.getText().trim();
            String role = roleComboBox.getValue();

            if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
                statusLabel.setText("Username, Password, and Full Name are required");
                return;
            }

            if (userManager.usernameExists(username)) {
                statusLabel.setText("Username already exists");
                return;
            }

            if (password.length() < 4) {
                statusLabel.setText("Password must be at least 4 characters");
                return;
            }

            User newUser = new User(username, password, role, fullName, email);
            boolean success = userManager.registerUser(newUser);

            if (success) {
                statusLabel.setText("User added successfully!");
                clearFields(usernameField, passwordField, fullNameField, emailField);
                userManager.loadUsersFromDatabase(); // Refresh the table
            } else {
                statusLabel.setText("Failed to add user");
            }
        });

        updateBtn.setOnAction(e -> {
            User selectedUser = userTable.getSelectionModel().getSelectedItem();
            if (selectedUser == null) {
                statusLabel.setText("Please select a user to update");
                return;
            }

            String newPassword = passwordField.getText();
            String newFullName = fullNameField.getText().trim();
            String newEmail = emailField.getText().trim();
            String newRole = roleComboBox.getValue();

            if (!newPassword.isEmpty()) {
                if (newPassword.length() < 4) {
                    statusLabel.setText("Password must be at least 4 characters");
                    return;
                }
                selectedUser.setPassword(newPassword);
            }

            if (!newFullName.isEmpty()) {
                selectedUser.setFullName(newFullName);
            }

            if (!newEmail.isEmpty()) {
                selectedUser.setEmail(newEmail);
            }

            selectedUser.setRole(newRole);

            boolean success = userManager.updateUser(selectedUser);
            if (success) {
                statusLabel.setText("User updated successfully!");
                clearFields(usernameField, passwordField, fullNameField, emailField);
                userManager.loadUsersFromDatabase(); // Refresh the table
                userTable.refresh();
            } else {
                statusLabel.setText("Failed to update user");
            }
        });

        deleteBtn.setOnAction(e -> {
            User selectedUser = userTable.getSelectionModel().getSelectedItem();
            if (selectedUser == null) {
                statusLabel.setText("Please select a user to delete");
                return;
            }

            User currentUser = UserManager.getCurrentUser();

            if (selectedUser.getUsername().equals(currentUser.getUsername())) {
                statusLabel.setText("You cannot delete your own account!");
                return;
            }

            if (!currentUser.getRole().equals("Admin")) {
                statusLabel.setText("Only Administrators can delete users!");
                return;
            }

            if (selectedUser.getRole().equals("Admin") && countAdmins() <= 1) {
                statusLabel.setText("Cannot delete the last admin user!");
                return;
            }

            boolean success = userManager.deleteUser(selectedUser.getUsername());
            if (success) {
                statusLabel.setText("User deleted successfully!");
                clearFields(usernameField, passwordField, fullNameField, emailField);
                userManager.loadUsersFromDatabase();
            } else {
                statusLabel.setText("Failed to delete user");
            }
        });

        refreshBtn.setOnAction(e -> {
            userManager.loadUsersFromDatabase();
            statusLabel.setText("User list refreshed");
        });

        backBtn.setOnAction(e -> {
            stage.setScene(DashboardScene.create(stage));
        });

        userTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                usernameField.setText(newSelection.getUsername());
                passwordField.clear(); // Clear password for security
                fullNameField.setText(newSelection.getFullName());
                emailField.setText(newSelection.getEmail());
                roleComboBox.setValue(newSelection.getRole());
            }
        });

        HBox formBox = new HBox(10, usernameField, passwordField, fullNameField, emailField, roleComboBox,
                addBtn, updateBtn, deleteBtn);
        formBox.setPadding(new Insets(10));

        HBox controlBox = new HBox(10, refreshBtn, backBtn);
        controlBox.setPadding(new Insets(0, 10, 10, 10));

        VBox layout = new VBox(10, title, formBox, controlBox, statusLabel, userTable);
        layout.setPadding(new Insets(10));
        layout.setStyle("-fx-background-color: #ecf0f1;");

        Scene scene = new Scene(layout, 900, 600);
        scene.getStylesheets().add(DashboardScene.class.getResource("/style.css").toExternalForm());

        return scene;
    }

    private static void clearFields(TextField username, PasswordField password, TextField fullName, TextField email) {
        username.clear();
        password.clear();
        fullName.clear();
        email.clear();
    }

    private static int countAdmins() {
        int count = 0;
        for (User user : userManager.getUsers()) {
            if (user.getRole().equals("Admin")) {
                count++;
            }
        }
        return count;
    }
}