package com.example.tumisanglecapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class CustomerManager {
    private ObservableList<Customer> customers = FXCollections.observableArrayList();

    public ObservableList<Customer> getCustomers() {
        return customers;
    }

    public void loadFromDatabase() {
        customers.clear();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM customers")) {
            while (rs.next()) {
                Customer c = new Customer(
                        rs.getString("customerID"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("meterNumber"),
                        rs.getDouble("usage")
                );
                customers.add(c);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean addCustomer(Customer c) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "INSERT INTO customers (customerID, name, address, meterNumber, usage, billAmount) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, c.getCustomerID());
            ps.setString(2, c.getName());
            ps.setString(3, c.getAddress());
            ps.setString(4, c.getMeterNumber());
            ps.setDouble(5, c.getUsage());
            ps.setDouble(6, c.getBillAmount());

            int rowsAffected = ps.executeUpdate();
            System.out.println("Add customer - Rows affected: " + rowsAffected);

            if (rowsAffected > 0) {
                customers.add(c); // Also add to local list
                loadFromDatabase();
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("SQL Error adding customer: " + e.getMessage());
            System.err.println("Customer ID: " + c.getCustomerID());
            e.printStackTrace();
            return false;
        }
    }

    public void updateCustomer(Customer c) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "UPDATE customers SET name=?, address=?, meterNumber=?, usage=?, billAmount=? WHERE customerID=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, c.getName());
            ps.setString(2, c.getAddress());
            ps.setString(3, c.getMeterNumber());
            ps.setDouble(4, c.getUsage());
            ps.setDouble(5, c.getBillAmount());
            ps.setString(6, c.getCustomerID());
            ps.executeUpdate();
            loadFromDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteCustomer(String id) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM customers WHERE customerID=?");
            ps.setString(1, id);
            ps.executeUpdate();
            loadFromDatabase();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ObservableList<Customer> search(String query) {
        ObservableList<Customer> results = FXCollections.observableArrayList();
        String sql = "SELECT * FROM customers WHERE customerID LIKE ? OR name LIKE ?";
        try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + query + "%");
            ps.setString(2, "%" + query + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                results.add(new Customer(
                        rs.getString("customerID"),
                        rs.getString("name"),
                        rs.getString("address"),
                        rs.getString("meterNumber"),
                        rs.getDouble("usage")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }
}
