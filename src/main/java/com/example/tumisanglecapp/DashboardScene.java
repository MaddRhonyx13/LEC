package com.example.tumisanglecapp;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.io.FileWriter;
import java.io.IOException;
import javafx.util.Duration;
import java.time.format.DateTimeFormatter;

public class DashboardScene {
    public static Scene create(Stage stage) {
        HBox headerBox = createHeader(stage);

        HBox sessionPanel = createSessionPanel(stage);

        CustomerManager manager = new CustomerManager();
        manager.loadFromDatabase();

        User currentUser = UserManager.getCurrentUser();
        String userRole = currentUser != null ? currentUser.getRole() : "Reader";

        TextField idField = new TextField(); idField.setPromptText("Customer ID");
        TextField nameField = new TextField(); nameField.setPromptText("Name");
        TextField addressField = new TextField(); addressField.setPromptText("Address");
        TextField meterField = new TextField(); meterField.setPromptText("Meter Number");
        TextField usageField = new TextField(); usageField.setPromptText("Usage (kWh)");

        Button addBtn = new Button("Add");
        addBtn.getStyleClass().add("btn-success");

        Button updateBtn = new Button("Update");
        updateBtn.getStyleClass().add("btn-primary");

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");

        Button printBtn = new Button("Print Receipt");
        printBtn.getStyleClass().add("btn-warning");

        Button userManagementBtn = new Button("User Management");
        userManagementBtn.getStyleClass().add("btn-info");

        Button paymentBtn = new Button("Process Payment");
        paymentBtn.getStyleClass().add("payment-action-btn");

        Button searchBtn = new Button("Search");
        searchBtn.getStyleClass().add("btn-primary");

        Button logoutButton = new Button("Logout");
        logoutButton.getStyleClass().add("btn-danger");

        Button sessionDetailsButton = new Button("Session Info");
        sessionDetailsButton.getStyleClass().add("btn-secondary");

        applyRoleBasedAccess(userRole, addBtn, updateBtn, deleteBtn, printBtn, userManagementBtn);

        manager.loadFromDatabase();

        Label sessionInfo = new Label();
        sessionInfo.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        if (currentUser != null) {
            sessionInfo.setText("User: " + currentUser.getFullName() +
                    " | Role: " + currentUser.getRole() +
                    " | Username: " + currentUser.getUsername());
        } else {
            sessionInfo.setText("No user session - Please login");
        }

        logoutButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        sessionDetailsButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        logoutButton.setOnAction(e -> {
            UserManager.setCurrentUser(null);
            stage.setScene(LoginScene.create(stage));
        });

        sessionDetailsButton.setOnAction(e -> {
            showSessionDetails(currentUser);
        });

        HBox sessionBox = new HBox(10, sessionInfo, sessionDetailsButton, logoutButton);
        sessionBox.setStyle("-fx-alignment: center-left; -fx-padding: 10px; -fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7;");

        Label userInfo = new Label("Logged in as: " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        userInfo.setStyle("-fx-font-weight: bold; -fx-font-size: 20px; -fx-padding: 10px;");

        logoutButton.setOnAction(e -> {
            UserManager.setCurrentUser(null);
            stage.setScene(LoginScene.create(stage));
        });

        manager.loadFromDatabase();

        TableView<Customer> table = new TableView<>();
        TableColumn<Customer, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getCustomerID()));

        TableColumn<Customer, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getName()));

        TableColumn<Customer, Number> usageCol = new TableColumn<>("Usage");
        usageCol.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(data.getValue().getUsage()));

        TableColumn<Customer, Number> billCol = new TableColumn<>("Bill (M)");
        billCol.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(data.getValue().getBillAmount()));

        table.getColumns().addAll(idCol, nameCol, usageCol, billCol);
        table.setItems(manager.getCustomers());

        TextField searchField = new TextField(); searchField.setPromptText("Search...");

        searchBtn.setOnAction(e -> {
            String query = searchField.getText();
            if (query.isEmpty()) {
                manager.loadFromDatabase();
                table.setItems(manager.getCustomers());
            } else {
                table.setItems(manager.search(query));
            }
        });

        addBtn.setOnAction(e -> {
            if (!userRole.equals("Admin") && !userRole.equals("Cashier")) {
                showAlert("Access Denied", "Only Admin and Cashier can add customers.");
                return;
            }
            try {
                if (idField.getText().isEmpty() || nameField.getText().isEmpty() || addressField.getText().isEmpty() ||
                        meterField.getText().isEmpty() || usageField.getText().isEmpty()) {
                    showAlert("Error", "All fields are required.");
                    return;
                }

                String customerId = idField.getText().trim();
                double usage = Double.parseDouble(usageField.getText());

                for (Customer existing : manager.getCustomers()) {
                    if (existing.getCustomerID().equals(customerId)) {
                        showAlert("Error", "Customer ID already exists! Use a unique ID.");
                        return;
                    }
                }

                Customer c = new Customer(
                        customerId,
                        nameField.getText().trim(),
                        addressField.getText().trim(),
                        meterField.getText().trim(),
                        usage
                );

                boolean success = manager.addCustomer(c);
                if (success) {
                    manager.loadFromDatabase();
                    table.setItems(manager.getCustomers());
                    idField.clear();
                    nameField.clear();
                    addressField.clear();
                    meterField.clear();
                    usageField.clear();
                    showAlert("Success", "Customer added successfully!");
                } else {
                    showAlert("Error", "Failed to add customer. Check console for details.");
                }
            } catch (NumberFormatException ex) {
                showAlert("Error", "Invalid usage value. Please enter a number.");
            } catch (Exception ex) {
                showAlert("Error", "Unexpected error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        updateBtn.setOnAction(e -> {
            if (!userRole.equals("Admin") && !userRole.equals("Cashier")) {
                showAlert("Access Denied", "Only Admin and Cashier can update customers.");
                return;
            }
            Customer selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    if (idField.getText().isEmpty() || nameField.getText().isEmpty() || addressField.getText().isEmpty() ||
                            meterField.getText().isEmpty() || usageField.getText().isEmpty()) {
                        showAlert("Error", "All fields are required for update.");
                        return;
                    }
                    double usage = Double.parseDouble(usageField.getText());
                    Customer c = new Customer(
                            idField.getText(),
                            nameField.getText(),
                            addressField.getText(),
                            meterField.getText(),
                            usage
                    );
                    manager.updateCustomer(c);
                    manager.loadFromDatabase(); // Refresh
                    table.setItems(manager.getCustomers());
                    showAlert("Updated", "Customer updated successfully!");
                } catch (NumberFormatException ex) {
                    showAlert("Error", "Invalid usage value. Please enter a number.");
                } catch (Exception ex) {
                    showAlert("Error", "Failed to update customer.");
                    ex.printStackTrace();
                }
            } else {
                showAlert("Warning", "Select a customer to update.");
            }
        });

        deleteBtn.setOnAction(e -> {
            if (!userRole.equals("Admin")) {
                showAlert("Access Denied", "Only Admin can delete customers.");
                return;
            }
            Customer selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                manager.deleteCustomer(selected.getCustomerID());
                manager.loadFromDatabase();
                table.setItems(manager.getCustomers());
                showAlert("Deleted", "Customer deleted successfully!");
            } else {
                showAlert("Warning", "Please select a customer to delete.");
            }
        });

        printBtn.setOnAction(e -> {
            Customer selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                printReceipt(selected);
                showAlert("Receipt Generated",
                        "Receipt saved under /receipts/" + selected.getCustomerID() + "_receipt.txt");
            } else {
                showAlert("Warning", "Please select a customer to print receipt for.");
            }
        });

        paymentBtn.setOnAction(e -> {
            Customer selected = table.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (RoleManager.canPrintReceipts(UserManager.getCurrentUser().getRole())) {
                    stage.setScene(PaymentScene.create(stage, selected));
                } else {
                    showAlert("Access Denied", "Only Admin and Cashier can process payments.");
                }
            } else {
                showAlert("Warning", "Please select a customer to process payment for.");
            }
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                idField.setText(newSelection.getCustomerID());
                nameField.setText(newSelection.getName());
                addressField.setText(newSelection.getAddress());
                meterField.setText(newSelection.getMeterNumber());
                usageField.setText(String.valueOf(newSelection.getUsage()));
            }
        });

        userManagementBtn.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");

        userManagementBtn.setOnAction(e -> {
            if (!userRole.equals("Admin")) {
                showAlert("Access Denied", "Only Admin can access user management.");
                return;
            }
            stage.setScene(UserManagementScene.create(stage));

            if (currentUser != null && currentUser.getRole().equals("Admin")) {
                stage.setScene(UserManagementScene.create(stage));
            } else {
                showAlert("Access Denied", "Only administrators can access user management.");
            }
        });



        HBox form = new HBox(10, idField, nameField, addressField, meterField, usageField, addBtn, updateBtn, deleteBtn, printBtn, userManagementBtn);
        HBox searchBox = new HBox(10, searchField, searchBtn, paymentBtn);

        HBox userBox = new HBox(10, userInfo, logoutButton);
        userBox.setStyle("-fx-alignment: center-left; -fx-padding: 10px;");

        VBox layout = new VBox(10, headerBox, sessionPanel, userBox, form, searchBox, table);
        layout.setPadding(new Insets(10));
        layout.getStyleClass().add("dashboard-container");

        Scene scene = new Scene(layout, 1200, 700);
        scene.getStylesheets().add(DashboardScene.class.getResource("/style.css").toExternalForm());
        return scene;

    }

    private static void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setContentText(msg);
        a.showAndWait();
    }

    private static HBox createHeader(Stage stage) {
        ImageView logo = new ImageView();
        try {
            Image logoImage = new Image(DashboardScene.class.getResourceAsStream("/LEC-logo.png"));
            logo.setImage(logoImage);
            logo.setFitHeight(50);
            logo.setFitWidth(200);
            logo.setPreserveRatio(true);
            logo.getStyleClass().add("dashboard-logo-image");
        } catch (Exception e) {
            System.out.println("Logo not found");
        }

        VBox titleBox = new VBox();
        Label mainTitle = new Label("LESOTHO ELECTRICITY COMPANY (PTY)LTD");
        mainTitle.getStyleClass().add("header-title-main");
        Label subTitle = new Label("Billing Management System");
        subTitle.getStyleClass().add("header-subtitle-main");
        titleBox.getChildren().addAll(mainTitle, subTitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        User currentUser = UserManager.getCurrentUser();
        Label userInfo = new Label();
        if (currentUser != null) {
            userInfo.setText("Welcome, " + currentUser.getFullName());
        }
        userInfo.getStyleClass().add("session-info-label");

        HBox header = new HBox(15, logo, titleBox, spacer, userInfo);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(15));
        header.getStyleClass().add("header-main");

        return header;
    }


    private static void showSessionDetails(User user) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Session Information");
        alert.setHeaderText("Current User Session Details");

        if (user != null) {
            String sessionInfo = String.format(
                    "Full Name: %s\nUsername: %s\nRole: %s\nEmail: %s\nLogin Time: %s",
                    user.getFullName(),
                    user.getUsername(),
                    user.getRole(),
                    user.getEmail(),
                    java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
            );
            alert.setContentText(sessionInfo);
        } else {
            alert.setContentText("No active user session");
        }

        alert.showAndWait();
    }

    private static void printReceipt(Customer c) {
        try {
            java.io.File folder = new java.io.File("receipts");
            if (!folder.exists()) folder.mkdir();
            FileWriter writer = new FileWriter("receipts/" + c.getCustomerID() + "_" + c.getName() + "_receipt.txt");
            writer.write("=== LEC BILL RECEIPT ===\n");
            writer.write("Customer: " + c.getName() + "\n");
            writer.write("Usage: " + c.getUsage() + " kWh\n");
            writer.write("Bill Amount: M" + c.getBillAmount() + "\n");
            writer.write("=========================\n");
            writer.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private static HBox createSessionPanel(Stage stage) {

        User currentUser = UserManager.getCurrentUser();

        Label userLabel = new Label();
        Label roleLabel = new Label();
        Label capabilitiesLabel = new Label();

        if (currentUser != null) {
            userLabel.setText("User: " + currentUser.getFullName());
            roleLabel.setText("Role: " + currentUser.getRole());
            capabilitiesLabel.setText("Capabilities: " +
                    RoleManager.getRoleDescription(currentUser.getRole()));
        }

        userLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");
        roleLabel.setStyle("-fx-text-fill: #2980b9;");
        capabilitiesLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        Label sessionTimeLabel = new Label();
        Label sessionDurationLabel = new Label();

        if (currentUser != null) {
            userLabel.setText("User: " + currentUser.getFullName());
            roleLabel.setText("Role: " + currentUser.getRole());
            sessionTimeLabel.setText("Logged in: " +
                    UserManager.getLoginTime().format(DateTimeFormatter.ofPattern("HH:mm:ss")));

            Timeline sessionTimer = new Timeline(
                    new KeyFrame(Duration.seconds(1), e -> {
                        sessionDurationLabel.setText("Session: " + UserManager.getSessionDuration());
                    })
            );
            sessionTimer.setCycleCount(Timeline.INDEFINITE);
            sessionTimer.play();
        }

        userLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #27ae60;");
        roleLabel.setStyle("-fx-text-fill: #2980b9;");
        sessionTimeLabel.setStyle("-fx-text-fill: #7f8c8d;");
        sessionDurationLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #e67e22;");

        Button logoutBtn = new Button("Logout");
        Button refreshBtn = new Button("Refresh Session");

        logoutBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
        refreshBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");

        logoutBtn.setOnAction(e -> {
            UserManager.logout();
        });

        refreshBtn.setOnAction(e -> {
            showSessionDetails(currentUser);
        });

        VBox sessionInfo = new VBox(5, userLabel, roleLabel, sessionTimeLabel, sessionDurationLabel);
        HBox sessionControls = new HBox(10, refreshBtn, logoutBtn);

        VBox sessionPanel = new VBox(10, sessionInfo, sessionControls);
        sessionPanel.setStyle("-fx-padding: 15px; -fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; -fx-border-radius: 5px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,.5), 10, .5, 0, 5)");

        HBox container = new HBox(sessionPanel);
        container.setStyle("-fx-padding: 10px;");

        return container;
    }

    private static void applyRoleBasedAccess(String role, Button addBtn, Button updateBtn,
                                             Button deleteBtn, Button printBtn, Button userManagementBtn) {
        switch (role) {
            case "Admin":
                // All buttons enabled with proper styling
                addBtn.getStyleClass().add("btn-success");
                updateBtn.getStyleClass().add("btn-primary");
                deleteBtn.getStyleClass().add("btn-danger");
                printBtn.getStyleClass().add("btn-warning");
                userManagementBtn.getStyleClass().add("btn-info");
                break;

            case "Cashier":
                addBtn.getStyleClass().add("btn-success");
                updateBtn.getStyleClass().add("btn-primary");
                deleteBtn.getStyleClass().add("btn-disabled");
                deleteBtn.setDisable(true);
                printBtn.getStyleClass().add("btn-warning");
                userManagementBtn.getStyleClass().add("btn-disabled");
                userManagementBtn.setDisable(true);
                break;

            case "Reader":
                addBtn.getStyleClass().add("btn-disabled");
                addBtn.setDisable(true);
                updateBtn.getStyleClass().add("btn-disabled");
                updateBtn.setDisable(true);
                deleteBtn.getStyleClass().add("btn-disabled");
                deleteBtn.setDisable(true);
                printBtn.getStyleClass().add("btn-disabled");
                printBtn.setDisable(true);
                userManagementBtn.getStyleClass().add("btn-disabled");
                userManagementBtn.setDisable(true);
                break;
        }
    }
}