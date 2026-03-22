package com.billing.service;

import com.billing.model.*;
import java.io.*;
import java.util.List;

public class ExportService {
    private InvoiceService invoiceService;
    private PaymentService paymentService;
    private ReportingService reportingService;

    public ExportService(InvoiceService invoiceService, PaymentService paymentService, ReportingService reportingService) {
        this.invoiceService = invoiceService;
        this.paymentService = paymentService;
        this.reportingService = reportingService;
    }

    public void exportInvoiceToFile(int invoiceId, String filePath) {
        Invoice invoice = invoiceService.getInvoice(invoiceId);
        if (invoice != null) {
            try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
                writer.println("Invoice ID: " + invoice.getId());
                writer.println("Customer: " + invoice.getCustomer().getName());
                writer.println("Date: " + invoice.getDate());
                writer.println("Items:");
                for (InvoiceItem item : invoice.getItems()) {
                    writer.println(item.getProduct().getName() + " x" + item.getQuantity() + " = " + (item.getQuantity() * item.getProduct().getPrice()));
                }
                writer.println("Subtotal: " + invoice.getSubtotal());
                writer.println("Tax: " + invoice.getTax());
                writer.println("Total: " + invoice.getTotal());
                writer.println("Status: " + invoice.getStatus());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void exportReportToFile(String filePath) {
        String report = reportingService.generateReport();
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println(report);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void exportPaymentsToFile(String filePath) {
        List<Payment> payments = paymentService.getAllPayments();
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            writer.println("Payment History");
            for (Payment payment : payments) {
                writer.println(payment.toString());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}