package com.billing.service;

import com.billing.model.*;
import java.io.*;
import java.util.*;

public class PaymentService {
    private Map<Integer, Payment> payments = new HashMap<>();
    private int nextId = 1;
    private InvoiceService invoiceService;

    public PaymentService(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    public Payment recordPayment(int invoiceId, double amount, String method) {
        Invoice invoice = invoiceService.getInvoice(invoiceId);
        if (invoice == null) return null;
        Payment payment = new Payment(nextId++, invoice, amount, method);
        payments.put(payment.getId(), payment);
        // Update invoice status if fully paid
        double totalPaid = getTotalPaidForInvoice(invoiceId);
        if (totalPaid >= invoice.getTotal()) {
            invoice.setStatus("Paid");
        } else if (totalPaid > 0) {
            invoice.setStatus("Partial");
        }
        return payment;
    }

    public double getTotalPaidForInvoice(int invoiceId) {
        return payments.values().stream()
                .filter(p -> p.getInvoice().getId() == invoiceId)
                .mapToDouble(Payment::getAmount)
                .sum();
    }

    public double getRemainingForInvoice(int invoiceId) {
        Invoice invoice = invoiceService.getInvoice(invoiceId);
        if (invoice == null) return 0;
        return invoice.getTotal() - getTotalPaidForInvoice(invoiceId);
    }

    public List<Payment> getPaymentsForInvoice(int invoiceId) {
        return payments.values().stream()
                .filter(p -> p.getInvoice().getId() == invoiceId)
                .collect(ArrayList::new, (list, p) -> list.add(p), ArrayList::addAll);
    }

    public List<Payment> getAllPayments() {
        return new ArrayList<>(payments.values());
    }

    public void saveToFile(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (Payment p : payments.values()) {
                writer.println(p.getId() + "," + p.getInvoice().getId() + "," + p.getAmount() + "," + p.getMethod() + "," + p.getDate());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadFromFile(String filePath, InvoiceService invoiceService) {
        payments.clear();
        nextId = 1;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 5) {
                    int id = Integer.parseInt(parts[0]);
                    int invoiceId = Integer.parseInt(parts[1]);
                    double amount = Double.parseDouble(parts[2]);
                    String method = parts[3];
                    // Date skip
                    Invoice invoice = invoiceService.getInvoice(invoiceId);
                    if (invoice != null) {
                        Payment payment = new Payment(id, invoice, amount, method);
                        payments.put(id, payment);
                        nextId = Math.max(nextId, id + 1);
                    }
                }
            }
        } catch (IOException e) {
            // File not found or error, start fresh
        }
    }
}