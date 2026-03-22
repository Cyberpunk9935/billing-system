package com.billing.model;

import java.time.LocalDateTime;

public class Payment {
    private int id;
    private Invoice invoice;
    private double amount;
    private LocalDateTime date;
    private String method; // e.g., Cash, Credit Card

    public Payment(int id, Invoice invoice, double amount, String method) {
        this.id = id;
        this.invoice = invoice;
        this.amount = amount;
        this.date = LocalDateTime.now();
        this.method = method;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Invoice getInvoice() { return invoice; }
    public void setInvoice(Invoice invoice) { this.invoice = invoice; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    @Override
    public String toString() {
        return "Payment{" +
                "id=" + id +
                ", invoiceId=" + invoice.getId() +
                ", amount=" + amount +
                ", method='" + method + '\'' +
                ", date=" + date +
                '}';
    }
}