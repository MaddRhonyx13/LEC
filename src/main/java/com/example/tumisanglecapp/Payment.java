package com.example.tumisanglecapp;

import java.time.LocalDate;

public class Payment {
    private String paymentID;
    private String customerID;
    private double amountPaid;
    private LocalDate paymentDate;
    private String paymentMethod;
    private String transactionReference;
    private String status;
    private String notes;

    public Payment(String paymentID, String customerID, double amountPaid, String paymentMethod,
                   String transactionReference, String status, String notes) {
        this.paymentID = paymentID;
        this.customerID = customerID;
        this.amountPaid = amountPaid;
        this.paymentDate = LocalDate.now();
        this.paymentMethod = paymentMethod;
        this.transactionReference = transactionReference;
        this.status = status;
        this.notes = notes;
    }

    public String getPaymentID() { return paymentID; }
    public String getCustomerID() { return customerID; }
    public double getAmountPaid() { return amountPaid; }
    public LocalDate getPaymentDate() { return paymentDate; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getTransactionReference() { return transactionReference; }
    public String getStatus() { return status; }
    public String getNotes() { return notes; }

    public void setStatus(String status) { this.status = status; }
    public void setNotes(String notes) { this.notes = notes; }
}
