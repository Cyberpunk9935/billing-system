package com.billing.service;

import com.billing.model.*;
import java.time.LocalDate;
import java.util.*;

public class ReportingService {
    private InvoiceService invoiceService;
    private PaymentService paymentService;

    public ReportingService(InvoiceService invoiceService, PaymentService paymentService) {
        this.invoiceService = invoiceService;
        this.paymentService = paymentService;
    }

    public double getTotalRevenue() {
        return invoiceService.getAllInvoices().stream()
                .filter(i -> "Paid".equals(i.getStatus()))
                .mapToDouble(Invoice::getTotal)
                .sum();
    }

    public double getPendingPayments() {
        return invoiceService.getAllInvoices().stream()
                .filter(i -> !"Paid".equals(i.getStatus()))
                .mapToDouble(Invoice::getTotal)
                .sum();
    }

    public Map<String, Double> getMonthlyRevenue(int year) {
        Map<String, Double> monthly = new HashMap<>();
        for (Invoice invoice : invoiceService.getAllInvoices()) {
            if ("Paid".equals(invoice.getStatus()) && invoice.getDate().getYear() == year) {
                String month = invoice.getDate().getMonth().toString();
                monthly.put(month, monthly.getOrDefault(month, 0.0) + invoice.getTotal());
            }
        }
        return monthly;
    }

    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Financial Report\n");
        report.append("Total Revenue: ").append(getTotalRevenue()).append("\n");
        report.append("Pending Payments: ").append(getPendingPayments()).append("\n");
        report.append("Monthly Revenue (2023): ").append(getMonthlyRevenue(2023)).append("\n");
        return report.toString();
    }
}