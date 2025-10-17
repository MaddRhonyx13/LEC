package com.example.tumisanglecapp;

import java.sql.*;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:lec.db";

    static {
        try {
            Class.forName("org.sqlite.JDBC");
            System.out.println("SQLite JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found!");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        System.out.println("Database connection established");
        return conn;
    }

    public static void initializeDB() {
        String createCustomersTable = """
        CREATE TABLE IF NOT EXISTS customers (
            customerID TEXT PRIMARY KEY,
            name TEXT NOT NULL,
            address TEXT,
            meterNumber TEXT,
            usage REAL DEFAULT 0,
            billAmount REAL DEFAULT 0
        );
    """;

        String createUsersTable = """
        CREATE TABLE IF NOT EXISTS users (
            username TEXT PRIMARY KEY,
            password TEXT NOT NULL,
            role TEXT NOT NULL,
            fullName TEXT NOT NULL,
            email TEXT
        );
    """;

        String createBillsTable = """
        CREATE TABLE IF NOT EXISTS bills (
            billID TEXT PRIMARY KEY,
            customerID TEXT NOT NULL,
            billDate DATE NOT NULL,
            dueDate DATE NOT NULL,
            amountDue REAL NOT NULL,
            amountPaid REAL DEFAULT 0,
            status TEXT DEFAULT 'Unpaid',
            lateFee REAL DEFAULT 0,
            FOREIGN KEY (customerID) REFERENCES customers(customerID)
        );
    """;

        String createPaymentsTable = """
        CREATE TABLE IF NOT EXISTS payments (
            paymentID TEXT PRIMARY KEY,
            customerID TEXT NOT NULL,
            amountPaid REAL NOT NULL,
            paymentDate DATE NOT NULL,
            paymentMethod TEXT NOT NULL,
            transactionReference TEXT,
            status TEXT DEFAULT 'Completed',
            notes TEXT,
            FOREIGN KEY (customerID) REFERENCES customers(customerID)
        );
    """;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(createCustomersTable);
            stmt.execute(createUsersTable);
            stmt.execute(createBillsTable);
            stmt.execute(createPaymentsTable);

            createDefaultAdmin();
            System.out.println("Database initialized successfully!");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private static void createDefaultAdmin() {
        String checkAdmin = "SELECT COUNT(*) FROM users WHERE username = 'admin'";
        String insertAdmin = "INSERT INTO users (username, password, role, fullName, email) VALUES ('admin', 'admin123', 'Admin', 'System Administrator', 'admin@lec.co.ls')";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkAdmin)) {

            if (rs.next() && rs.getInt(1) == 0) {
                stmt.execute(insertAdmin);
                System.out.println("Default admin user created!");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Test method to verify database connection
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            System.out.println("✅ Database connection test: SUCCESS");
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Database connection test: FAILED - " + e.getMessage());
            return false;
        }
    }
}
