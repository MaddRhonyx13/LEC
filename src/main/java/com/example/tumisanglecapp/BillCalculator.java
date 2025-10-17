package com.example.tumisanglecapp;

public class BillCalculator {
    public static double calculateBill(double units) {
        if (units <= 100) return units * 1.20;
        else if (units <= 300) return (100 * 1.20) + (units - 100) * 1.50;
        else return (100 * 1.20) + (200 * 1.50) + (units - 300) * 2.00;
    }
}