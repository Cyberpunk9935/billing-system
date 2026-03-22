package com.billing.model;

import java.util.List;
import java.util.ArrayList;

public class Customer {
    private int id;
    private String name;
    private String email;
    private String contact;
    private boolean isVip;
    private boolean isActive;
    private List<Invoice> invoiceHistory;

    public Customer(int id, String name, String email, String contact) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.contact = contact;
        this.isVip = false;
        this.isActive = true;
        this.invoiceHistory = new ArrayList<>();
    }

    public Customer(int id, String name, String email, String contact, boolean isVip, boolean isActive) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.contact = contact;
        this.isVip = isVip;
        this.isActive = isActive;
        this.invoiceHistory = new ArrayList<>();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public boolean isVip() { return isVip; }
    public void setVip(boolean vip) { isVip = vip; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public List<Invoice> getInvoiceHistory() { return invoiceHistory; }
    public void addInvoice(Invoice invoice) { this.invoiceHistory.add(invoice); }

    @Override
    public String toString() {
        return "Customer{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", contact='" + contact + '\'' +
                '}';
    }
}