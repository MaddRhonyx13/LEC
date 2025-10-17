package com.example.tumisanglecapp;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class UserManager {

    private ObservableList<User> users = FXCollections.observableArrayList();
    private static User currentUser;
    private static java.time.LocalDateTime loginTime;

    public ObservableList<User> getUsers() {
        return users;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public void loadUsersFromDatabase() {
        users.clear();
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
            while (rs.next()) {
                User user = new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("fullName"),
                        rs.getString("email")
                );
                users.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean registerUser(User user) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "INSERT INTO users (username, password, role, fullName, email) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword()); // In production, hash this!
            ps.setString(3, user.getRole());
            ps.setString(4, user.getFullName());
            ps.setString(5, user.getEmail());

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                users.add(user);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public User authenticate(String username, String password) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role"),
                        rs.getString("fullName"),
                        rs.getString("email")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean usernameExists(String username) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
        loginTime = java.time.LocalDateTime.now();
        logSession("LOGIN", user);
    }

    public static void logout() {
        logSession("LOGOUT", currentUser);
        currentUser = null;
        loginTime = null;
    }

    public static java.time.LocalDateTime getLoginTime() {
        return loginTime;
    }

    public static String getSessionDuration() {
        if (loginTime == null) return "No active session";

        java.time.Duration duration = java.time.Duration.between(loginTime, java.time.LocalDateTime.now());
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    private static void logSession(String action, User user) {
        String timestamp = java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String logMessage = String.format("[%s] %s - User: %s", timestamp, action,
                user != null ? user.getUsername() : "Unknown");

        System.out.println("SESSION LOG: " + logMessage);

        try (java.io.FileWriter writer = new java.io.FileWriter("session_log.txt", true)) {
            writer.write(logMessage + "\n");
        } catch (java.io.IOException e) {
            System.err.println("Failed to write session log: " + e.getMessage());
        }
    }

    public boolean updateUser(User user) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "UPDATE users SET password = ?, role = ?, fullName = ?, email = ? WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, user.getPassword());
            ps.setString(2, user.getRole());
            ps.setString(3, user.getFullName());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getUsername());

            int rowsAffected = ps.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("SQL Error updating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteUser(String username) {
        try (Connection conn = DatabaseHelper.getConnection()) {
            String sql = "DELETE FROM users WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);

            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                users.removeIf(user -> user.getUsername().equals(username));
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("SQL Error deleting user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public User getUserByUsername(String username) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

}
