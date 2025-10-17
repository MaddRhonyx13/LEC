package com.example.tumisanglecapp;


import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PaymentHistoryScene {
    public static Scene create(Stage stage, Customer customer) {
        PaymentManager paymentManager = new PaymentManager();

        Label title = new Label("Payment History - " + customer.getName());
        title.getStyleClass().add("header-title-section");

        TableView<Payment> paymentTable = new TableView<>();
        paymentTable.setItems(paymentManager.getPaymentHistory(customer.getCustomerID()));

        TableColumn<Payment, String> paymentIdCol = new TableColumn<>("Payment ID");
        paymentIdCol.setCellValueFactory(new PropertyValueFactory<>("paymentID"));

        TableColumn<Payment, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("paymentDate"));

        TableColumn<Payment, Double> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));

        TableColumn<Payment, String> methodCol = new TableColumn<>("Method");
        methodCol.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        TableColumn<Payment, String> referenceCol = new TableColumn<>("Reference");
        referenceCol.setCellValueFactory(new PropertyValueFactory<>("transactionReference"));

        TableColumn<Payment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        paymentTable.getColumns().addAll(paymentIdCol, dateCol, amountCol, methodCol, referenceCol, statusCol);

        Button backBtn = new Button("Back to Payment");
        backBtn.getStyleClass().add("btn-secondary");
        backBtn.setOnAction(e -> {
            stage.setScene(PaymentScene.create(stage, customer));
        });

        Button dashboardBtn = new Button("Back to Dashboard");
        dashboardBtn.getStyleClass().add("btn-primary");
        dashboardBtn.setOnAction(e -> {
            stage.setScene(DashboardScene.create(stage));
        });

        HBox buttonBox = new HBox(10, backBtn, dashboardBtn);
        buttonBox.setPadding(new Insets(10));

        VBox layout = new VBox(10, title, paymentTable, buttonBox);
        layout.setPadding(new Insets(10));

        Scene scene = new Scene(layout, 900, 600);
        scene.getStylesheets().add(PaymentHistoryScene.class.getResource("/style.css").toExternalForm());

        return scene;
    }

    public boolean processPayment(Payment payment) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            conn.setAutoCommit(false);

            try {
                String paymentSql = "INSERT INTO payments (paymentID, customerID, amountPaid, paymentDate, paymentMethod, transactionReference, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement paymentPs = conn.prepareStatement(paymentSql);
                paymentPs.setString(1, payment.getPaymentID());
                paymentPs.setString(2, payment.getCustomerID());
                paymentPs.setDouble(3, payment.getAmountPaid());
                paymentPs.setDate(4, Date.valueOf(payment.getPaymentDate()));
                paymentPs.setString(5, payment.getPaymentMethod());
                paymentPs.setString(6, payment.getTransactionReference());
                paymentPs.setString(7, payment.getStatus());
                paymentPs.setString(8, payment.getNotes());

                int paymentRows = paymentPs.executeUpdate();

                if (paymentRows > 0) {
                    boolean billUpdated = updateBillInDatabase(conn, payment.getCustomerID(), payment.getAmountPaid());

                    if (billUpdated) {
                        conn.commit();
                        //payments.add(payment);
                        //loadBillsFromDatabase();
                        return true;
                    }
                }

                conn.rollback();
                return false;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Error processing payment: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean updateBillInDatabase(Connection conn, String customerID, double amountPaid) throws SQLException {

        String findBillSql = "SELECT * FROM bills WHERE customerID = ? AND status IN ('Unpaid', 'Overdue', 'Partial') ORDER BY dueDate LIMIT 1";
        PreparedStatement findPs = conn.prepareStatement(findBillSql);
        findPs.setString(1, customerID);
        ResultSet rs = findPs.executeQuery();

        if (rs.next()) {
            String billID = rs.getString("billID");
            double currentAmountPaid = rs.getDouble("amountPaid");
            double amountDue = rs.getDouble("amountDue");
            double lateFee = rs.getDouble("lateFee");

            double newAmountPaid = currentAmountPaid + amountPaid;
            double totalDue = amountDue + lateFee;
            String newStatus;

            if (newAmountPaid >= totalDue) {
                newStatus = "Paid";
            } else if (newAmountPaid > 0) {
                newStatus = "Partial";
            } else {
                newStatus = "Unpaid";
            }

            String updateSql = "UPDATE bills SET amountPaid = ?, status = ? WHERE billID = ?";
            PreparedStatement updatePs = conn.prepareStatement(updateSql);
            updatePs.setDouble(1, newAmountPaid);
            updatePs.setString(2, newStatus);
            updatePs.setString(3, billID);

            int rowsAffected = updatePs.executeUpdate();
            return rowsAffected > 0;
        }

        return false;
    }

    public double getCustomerBalance(String customerID) {
        double balance = 0.0;
        String sql = "SELECT SUM(amountDue + lateFee - amountPaid) as balance FROM bills WHERE customerID = ? AND status IN ('Unpaid', 'Overdue', 'Partial')";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerID);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                balance = rs.getDouble("balance");
                if (rs.wasNull()) {
                    balance = 0.0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Math.max(0.0, balance);
    }
}
