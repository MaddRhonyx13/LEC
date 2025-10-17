package com.example.tumisanglecapp;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PaymentScene {
    private static PaymentManager paymentManager = new PaymentManager();
    private static Customer selectedCustomer;

    public static Scene create(Stage stage, Customer customer) {
        selectedCustomer = customer;
        paymentManager.loadBillsFromDatabase();
        paymentManager.loadPaymentsFromDatabase();

        Label title = new Label("Payment Processing - " + customer.getName());
        title.getStyleClass().add("header-title-section");

        Label customerInfo = new Label("Customer: " + customer.getName() + " | ID: " + customer.getCustomerID());
        customerInfo.getStyleClass().add("customerInfo");
        Label balanceLabel = new Label();
        double balance = paymentManager.getCustomerBalance(customer.getCustomerID());
        balanceLabel.setText("Outstanding Balance: M" + String.format("%.2f", balance));
        balanceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (balance > 0 ? "#e74c3c" : "#27ae60") + ";");

        Label amountLabel = new Label("Payment Amount (M):");
        TextField amountField = new TextField();
        amountField.setPromptText("0.00");

        Label methodLabel = new Label("Payment Method:");
        ComboBox<String> methodComboBox = new ComboBox<>();
        methodComboBox.getItems().addAll("Cash", "MobileMoney", "BankTransfer", "CreditCard");
        methodComboBox.setValue("Cash");

        Label referenceLabel = new Label("Transaction Reference:");
        TextField referenceField = new TextField();
        referenceField.setPromptText("Optional for Cash, Required for electronic payments");

        Label notesLabel = new Label("Notes:");
        TextArea notesArea = new TextArea();
        notesArea.setPrefRowCount(2);
        notesArea.setPromptText("Any additional notes...");

        Button processBtn = new Button("Process Payment");
        processBtn.getStyleClass().add("btn-success");

        Button generateBillBtn = new Button("Generate New Bill");
        generateBillBtn.getStyleClass().add("btn-primary");

        Button historyBtn = new Button("Payment History");
        historyBtn.getStyleClass().add("btn-warning");

        Button backBtn = new Button("Back to Dashboard");
        backBtn.getStyleClass().add("btn-secondary");

        /*processBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white;");
        generateBillBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white;");
        historyBtn.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white;");
        backBtn.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");*/

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-font-weight: bold;");

        TableView<Bill> billsTable = new TableView<>();
        billsTable.setItems(paymentManager.getCustomerBills(customer.getCustomerID()));

        TableColumn<Bill, String> billIdCol = new TableColumn<>("Bill ID");
        billIdCol.setCellValueFactory(new PropertyValueFactory<>("billID"));

        TableColumn<Bill, LocalDate> billDateCol = new TableColumn<>("Bill Date");
        billDateCol.setCellValueFactory(new PropertyValueFactory<>("billDate"));

        TableColumn<Bill, LocalDate> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));

        TableColumn<Bill, Double> amountCol = new TableColumn<>("Amount Due");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amountDue"));

        TableColumn<Bill, Double> paidCol = new TableColumn<>("Amount Paid");
        paidCol.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));

        TableColumn<Bill, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        TableColumn<Bill, Double> lateFeeCol = new TableColumn<>("Late Fee");
        lateFeeCol.setCellValueFactory(new PropertyValueFactory<>("lateFee"));


        TableColumn<Bill, Double> balanceCol = new TableColumn<>("Balance");
        balanceCol.setCellValueFactory(new PropertyValueFactory<>("balance"));

        TableColumn<Bill, Integer> overdueCol = new TableColumn<>("Days Overdue");
        overdueCol.setCellValueFactory(new PropertyValueFactory<>("daysOverdue"));

        billsTable.getColumns().addAll(billIdCol, billDateCol, dueDateCol, amountCol, paidCol, statusCol, lateFeeCol, balanceCol, overdueCol);

        processBtn.setOnAction(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());
                String method = methodComboBox.getValue();
                String reference = referenceField.getText().trim();
                String notes = notesArea.getText().trim();

                if (amount <= 0) {
                    statusLabel.setText("Payment amount must be greater than 0");
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                    return;
                }

                if (!method.equals("Cash") && reference.isEmpty()) {
                    statusLabel.setText("Transaction reference is required for " + method);
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                    return;
                }

                System.out.println("Processing payment:");
                System.out.println("Customer: " + customer.getCustomerID());
                System.out.println("Amount: M" + amount);
                System.out.println("Method: " + method);

                String paymentID = "PAY" + System.currentTimeMillis();
                Payment payment = new Payment(paymentID, customer.getCustomerID(), amount, method, reference, "Completed", notes);

                boolean success = paymentManager.processPayment(payment);
                if (success) {
                    statusLabel.setText("Payment processed successfully!");
                    statusLabel.setStyle("-fx-text-fill: #27ae60;");

                    // Force refresh all data
                    paymentManager.loadBillsFromDatabase();
                    paymentManager.loadPaymentsFromDatabase();

                    // Update balance
                    double newBalance = paymentManager.getCustomerBalance(customer.getCustomerID());
                    balanceLabel.setText("Outstanding Balance: M" + String.format("%.2f", newBalance));
                    balanceLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: " + (newBalance > 0 ? "#e74c3c" : "#27ae60") + ";");

                    // Clear form fields
                    amountField.clear();
                    referenceField.clear();
                    notesArea.clear();

                    // Refresh the bills table with updated data
                    ObservableList<Bill> updatedBills = paymentManager.getCustomerBills(customer.getCustomerID());
                    billsTable.setItems(updatedBills);

                    // Force table refresh
                    billsTable.refresh();

                    System.out.println("Payment successful! Refreshing bills table...");
                    System.out.println("Number of bills in table: " + updatedBills.size());

                    // Debug: Print all bills for this customer
                    for (Bill bill : updatedBills) {
                        System.out.println("Bill: " + bill.getBillID() +
                                " | Amount Due: " + bill.getAmountDue() +
                                " | Amount Paid: " + bill.getAmountPaid() +
                                " | Status: " + bill.getStatus() +
                                " | Late Fee: " + bill.getLateFee() +
                                " | Balance: " + bill.getBalance());
                    }
                } else {
                    statusLabel.setText("Failed to process payment");
                    statusLabel.setStyle("-fx-text-fill: #e74c3c;");
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Please enter a valid payment amount");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            }
        });


        generateBillBtn.setOnAction(e -> {
            String billID = "BILL" + System.currentTimeMillis();
            LocalDate billDate = LocalDate.now();
            LocalDate dueDate = billDate.plusDays(30);

            Bill newBill = new Bill(billID, customer.getCustomerID(), billDate, dueDate,
                    customer.getBillAmount(), 0.0, "Unpaid");

            boolean success = paymentManager.generateBill(newBill);
            if (success) {
                statusLabel.setText("New bill generated successfully! Due: " + dueDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                statusLabel.setStyle("-fx-text-fill: #27ae60;");
                paymentManager.loadBillsFromDatabase();
                billsTable.setItems(paymentManager.getCustomerBills(customer.getCustomerID()));
            } else {
                statusLabel.setText("Failed to generate bill");
                statusLabel.setStyle("-fx-text-fill: #e74c3c;");
            }
        });

        historyBtn.setOnAction(e -> {
            stage.setScene(PaymentHistoryScene.create(stage, customer));
        });

        backBtn.setOnAction(e -> {
            stage.setScene(DashboardScene.create(stage));
        });

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(10));

        formGrid.add(amountLabel, 0, 0);
        formGrid.add(amountField, 1, 0);
        formGrid.add(methodLabel, 0, 1);
        formGrid.add(methodComboBox, 1, 1);
        formGrid.add(referenceLabel, 0, 2);
        formGrid.add(referenceField, 1, 2);
        formGrid.add(notesLabel, 0, 3);
        formGrid.add(notesArea, 1, 3);

        HBox buttonBox = new HBox(10, processBtn, generateBillBtn, historyBtn, backBtn);
        buttonBox.setPadding(new Insets(10));

        VBox layout = new VBox(10, title, customerInfo, balanceLabel, formGrid, buttonBox, statusLabel, billsTable);
        layout.setPadding(new Insets(10));
        layout.setStyle("-fx-background-color: #ecf0f1;");
        Scene scene = new Scene(layout, 1000, 700);
        scene.getStylesheets().add(PaymentScene.class.getResource("/style.css").toExternalForm());

        return scene;
    }
}
