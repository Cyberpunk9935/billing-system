package com.billing.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

public class Invoice {
    private int id;
    private Customer customer;
    private List<InvoiceItem> items;
    private double subtotal;
    private double tax;
    private double total;
    private LocalDateTime date;
    private String status; // Paid, Pending, Overdue

    public Invoice(int id, Customer customer) {
        this.id = id;
        this.customer = customer;
        this.items = new ArrayList<>();
        this.date = LocalDateTime.now();
        this.status = "Pending";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public List<InvoiceItem> getItems() { return items; }
    public void addItem(InvoiceItem item) { this.items.add(item); calculateTotals(); }

    public boolean removeItem(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
            calculateTotals();
            return true;
        }
        return false;
    }

    public boolean updateItemQuantity(int index, int newQuantity) {
        if (index >= 0 && index < items.size() && newQuantity > 0) {
            items.get(index).setQuantity(newQuantity);
            calculateTotals();
            return true;
        }
        return false;
    }

    public double getSubtotal() { return subtotal; }
    public double getTax() { return tax; }
    public double getTotal() { return total; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    private void calculateTotals() {
        subtotal = items.stream().mapToDouble(item -> item.getQuantity() * item.getProduct().getPrice()).sum();
        tax = subtotal * 0.1; // 10% tax
        total = subtotal + tax;
    }

    @Override
    public String toString() {
        return "Invoice{" +
                "id=" + id +
                ", customer=" + customer.getName() +
                ", total=" + total +
                ", status='" + status + '\'' +
                ", date=" + date +
                '}';
    }
}