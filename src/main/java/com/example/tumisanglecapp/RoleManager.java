package com.example.tumisanglecapp;

public class RoleManager {

    public static boolean canManageUsers(String role) {
        return "Admin".equals(role);
    }

    public static boolean canAddCustomers(String role) {
        return "Admin".equals(role) || "Cashier".equals(role);
    }

    public static boolean canUpdateCustomers(String role) {
        return "Admin".equals(role) || "Cashier".equals(role);
    }

    public static boolean canDeleteCustomers(String role) {
        return "Admin".equals(role);
    }

    public static boolean canPrintReceipts(String role) {
        return "Admin".equals(role) || "Cashier".equals(role);
    }

    public static boolean canViewCustomers(String role) {
        return "Admin".equals(role) || "Cashier".equals(role) || "Reader".equals(role);
    }

    public static String getRoleDescription(String role) {
        switch (role) {
            case "Admin": return "Full system access - Can manage everything";
            case "Cashier": return "Customer service - Can add/update customers and process payments";
            case "Reader": return "View only - Can browse customer data but cannot make changes";
            default: return "Unknown role";
        }
    }
}
