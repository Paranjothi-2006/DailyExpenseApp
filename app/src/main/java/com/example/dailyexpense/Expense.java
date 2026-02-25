package com.example.dailyexpense;

public class Expense {
    private String amount;
    private String description;
    private String category;
    private String paymentMode;

    public Expense(String amount, String description, String category, String paymentMode) {
        this.amount = amount;
        this.description = description;
        this.category = category;
        this.paymentMode = paymentMode;
    }

    public String getAmount()      { return amount; }
    public String getDescription() { return description; }
    public String getCategory()    { return category; }
    public String getPaymentMode() { return paymentMode; }
}