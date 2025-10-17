package com.example.tumisanglecapp;

import java.time.LocalDate;

public class Bill {
    private String billID;
    private String customerID;
    private LocalDate billDate;
    private LocalDate dueDate;
    private double amountDue;
    private double amountPaid;
    private String status; // Paid, Unpaid, Overdue, Partial
    private double lateFee;
    private int daysOverdue;

    public Bill(String billID, String customerID, LocalDate billDate, LocalDate dueDate,
                double amountDue, double amountPaid, String status) {
        this.billID = billID;
        this.customerID = customerID;
        this.billDate = billDate;
        this.dueDate = dueDate;
        this.amountDue = amountDue;
        this.amountPaid = amountPaid;
        this.status = status;
        calculateLateFeeAndStatus(); // Fixed method name
    }

    private void calculateLateFeeAndStatus() {
        if (dueDate != null && LocalDate.now().isAfter(dueDate)) {
            daysOverdue = (int) java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());

            double baseLateFee = amountDue * 0.05;
            double dailyLateFee = amountDue * 0.01 * Math.min(daysOverdue, 15);
            lateFee = baseLateFee + dailyLateFee;

            if (status.equals("Unpaid") && daysOverdue > 0) {
                status = "Overdue";
            }
        } else {
            daysOverdue = 0;
            lateFee = 0.0;
        }
    }


    public double getTotalAmountDue() {
        return amountDue + lateFee;
    }

    public double getBalance() {
        double totalDue = amountDue + lateFee;
        return Math.max(0, totalDue - amountPaid);
    }

    public void processPayment(double paymentAmount) {
        this.amountPaid += paymentAmount;

        double totalDue = getTotalAmountDue();
        if (this.amountPaid >= totalDue) {
            this.status = "Paid";
            this.lateFee = 0.0;
        } else if (this.amountPaid > 0) {
            this.status = "Partial";
        } else {
            this.status = "Unpaid";
        }

        calculateLateFeeAndStatus();
    }

    public String getBillID() { return billID; }
    public String getCustomerID() { return customerID; }
    public LocalDate getBillDate() { return billDate; }
    public LocalDate getDueDate() { return dueDate; }
    public double getAmountDue() { return amountDue; }
    public double getAmountPaid() { return amountPaid; }
    public String getStatus() { return status; }
    public double getLateFee() { return lateFee; }
    public int getDaysOverdue() { return daysOverdue; } // THIS IS USED!

    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }
    public void setStatus(String status) { this.status = status; }
    public void setLateFee(double lateFee) { this.lateFee = lateFee; }
}
