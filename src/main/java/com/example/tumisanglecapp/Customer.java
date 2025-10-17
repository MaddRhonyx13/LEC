package com.example.tumisanglecapp;

public class Customer {
    private String customerID, name, address, meterNumber;
    private double usage, billAmount;

    public Customer(String id, String name, String address, String meter, double usage) {
        this.customerID = id;
        this.name = name;
        this.address = address;
        this.meterNumber = meter;
        this.usage = usage;
        this.billAmount = BillCalculator.calculateBill(usage);
    }

    public String getCustomerID() { return customerID; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getMeterNumber() { return meterNumber; }
    public double getUsage() { return usage; }
    public double getBillAmount() { return billAmount; }

    public void setUsage(double usage) {
        this.usage = usage;
        this.billAmount = BillCalculator.calculateBill(usage);
    }
}