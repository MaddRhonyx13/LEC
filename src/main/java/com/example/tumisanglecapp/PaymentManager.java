package com.example.tumisanglecapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;
import java.time.LocalDate;

public class PaymentManager {
    private ObservableList<Payment> payments = FXCollections.observableArrayList();
    private ObservableList<Bill> bills = FXCollections.observableArrayList();

    public ObservableList<Payment> getPayments() {
        return payments;
    }

    public ObservableList<Bill> getBills() {
        return bills;
    }

    public void loadPaymentsFromDatabase() {
        payments.clear();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM payments")) {
            while (rs.next()) {
                Payment payment = new Payment(
                        rs.getString("paymentID"),
                        rs.getString("customerID"),
                        rs.getDouble("amountPaid"),
                        rs.getString("paymentMethod"),
                        rs.getString("transactionReference"),
                        rs.getString("status"),
                        rs.getString("notes")
                );
                payments.add(payment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void loadBillsFromDatabase() {
        bills.clear();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM bills")) {
            while (rs.next()) {
                Bill bill = new Bill(
                        rs.getString("billID"),
                        rs.getString("customerID"),
                        rs.getDate("billDate").toLocalDate(),
                        rs.getDate("dueDate").toLocalDate(),
                        rs.getDouble("amountDue"),
                        rs.getDouble("amountPaid"),
                        rs.getString("status")
                );
                bills.add(bill);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean processPayment(Payment payment) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "INSERT INTO payments (paymentID, customerID, amountPaid, paymentDate, paymentMethod, transactionReference, status, notes) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, payment.getPaymentID());
            ps.setString(2, payment.getCustomerID());
            ps.setDouble(3, payment.getAmountPaid());
            ps.setDate(4, Date.valueOf(payment.getPaymentDate()));
            ps.setString(5, payment.getPaymentMethod());
            ps.setString(6, payment.getTransactionReference());
            ps.setString(7, payment.getStatus());
            ps.setString(8, payment.getNotes());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                // Update the corresponding bill
                updateBillAfterPayment(payment.getCustomerID(), payment.getAmountPaid());
                payments.add(payment);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void updateBillAfterPayment(String customerID, double amountPaid) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            // Find the most recent unpaid bill for this customer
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

                // Update the bill with new payment and status
                String updateSql = "UPDATE bills SET amountPaid = ?, status = ? WHERE billID = ?";
                PreparedStatement updatePs = conn.prepareStatement(updateSql);
                updatePs.setDouble(1, newAmountPaid);
                updatePs.setString(2, newStatus);
                updatePs.setString(3, billID);

                int rowsAffected = updatePs.executeUpdate();
                System.out.println("Bill updated - Rows affected: " + rowsAffected +
                        " | BillID: " + billID +
                        " | New Amount Paid: " + newAmountPaid +
                        " | New Status: " + newStatus);
            } else {
                System.out.println("No unpaid bill found for customer: " + customerID);
            }

            loadBillsFromDatabase(); // Refresh bills
        } catch (SQLException e) {
            System.err.println("Error updating bill after payment: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public boolean generateBill(Bill bill) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "INSERT INTO bills (billID, customerID, billDate, dueDate, amountDue, amountPaid, status, lateFee) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, bill.getBillID());
            ps.setString(2, bill.getCustomerID());
            ps.setDate(3, Date.valueOf(bill.getBillDate()));
            ps.setDate(4, Date.valueOf(bill.getDueDate()));
            ps.setDouble(5, bill.getAmountDue());
            ps.setDouble(6, bill.getAmountPaid());
            ps.setString(7, bill.getStatus());
            ps.setDouble(8, bill.getLateFee());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                bills.add(bill);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public ObservableList<Payment> getPaymentHistory(String customerID) {
        ObservableList<Payment> customerPayments = FXCollections.observableArrayList();
        String sql = "SELECT * FROM payments WHERE customerID = ? ORDER BY paymentDate DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerID);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Payment payment = new Payment(
                        rs.getString("paymentID"),
                        rs.getString("customerID"),
                        rs.getDouble("amountPaid"),
                        rs.getString("paymentMethod"),
                        rs.getString("transactionReference"),
                        rs.getString("status"),
                        rs.getString("notes")
                );
                customerPayments.add(payment);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customerPayments;
    }

    public ObservableList<Bill> getCustomerBills(String customerID) {
        ObservableList<Bill> customerBills = FXCollections.observableArrayList();
        String sql = "SELECT * FROM bills WHERE customerID = ? ORDER BY dueDate DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerID);
            ResultSet rs = ps.executeQuery();

            System.out.println("Loading bills for customer: " + customerID);
            int count = 0;
            while (rs.next()) {
                Bill bill = new Bill(
                        rs.getString("billID"),
                        rs.getString("customerID"),
                        rs.getDate("billDate").toLocalDate(),
                        rs.getDate("dueDate").toLocalDate(),
                        rs.getDouble("amountDue"),
                        rs.getDouble("amountPaid"),
                        rs.getString("status")
                );
                customerBills.add(bill);
                count++;

                System.out.println("Loaded bill: " + bill.getBillID() +
                        " | Paid: " + bill.getAmountPaid() +
                        " | Status: " + bill.getStatus());
            }
            System.out.println("Total bills loaded: " + count);
        } catch (SQLException e) {
            System.err.println("Error loading customer bills: " + e.getMessage());
            e.printStackTrace();
        }
        return customerBills;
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
            System.out.println("Calculated balance for " + customerID + ": M" + balance);
        } catch (SQLException e) {
            System.err.println("Error calculating balance: " + e.getMessage());
            e.printStackTrace();
        }
        return Math.max(0.0, balance);
    }
}