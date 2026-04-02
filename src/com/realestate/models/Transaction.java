package com.realestate.models;

import java.util.Date;

public class Transaction {
    private int transactionId;
    private int propertyId;
    private int buyerId;
    private double finalPrice;
    private String paymentMode;
    private Date transactionDate;

    public Transaction(int transactionId, int propertyId, int buyerId, double finalPrice, String paymentMode, Date transactionDate) {
        this.transactionId = transactionId;
        this.propertyId = propertyId;
        this.buyerId = buyerId;
        this.finalPrice = finalPrice;
        this.paymentMode = paymentMode;
        this.transactionDate = transactionDate;
    }

    public int getTransactionId() { return transactionId; }
    public int getPropertyId() { return propertyId; }
    public int getBuyerId() { return buyerId; }
    public double getFinalPrice() { return finalPrice; }
    public String getPaymentMode() { return paymentMode; }
    public Date getTransactionDate() { return transactionDate; }
}
