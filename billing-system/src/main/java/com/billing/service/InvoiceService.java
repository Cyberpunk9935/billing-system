package com.billing.service;

import com.billing.model.*;
import java.io.*;
import java.util.*;

public class InvoiceService {
    private Map<Integer, Invoice> invoices = new HashMap<>();
    private int nextId = 1;
    private CustomerService customerService;
    private ProductService productService;

    public InvoiceService(CustomerService customerService, ProductService productService) {
        this.customerService = customerService;
        this.productService = productService;
    }

    public Invoice createInvoice(int customerId) {
        Customer customer = customerService.getCustomer(customerId);
        if (customer == null) return null;
        Invoice invoice = new Invoice(nextId++, customer);
        invoices.put(invoice.getId(), invoice);
        customer.addInvoice(invoice);
        return invoice;
    }

    public void addItemToInvoice(int invoiceId, int productId, int quantity) {
        Invoice invoice = invoices.get(invoiceId);
        Product product = productService.getProduct(productId);
        if (invoice != null && product != null) {
            InvoiceItem item = new InvoiceItem(product, quantity);
            invoice.addItem(item);
        }
    }

    public boolean removeItemFromInvoice(int invoiceId, int itemIndex) {
        Invoice invoice = invoices.get(invoiceId);
        if (invoice != null) {
            return invoice.removeItem(itemIndex);
        }
        return false;
    }

    public boolean updateItemQuantity(int invoiceId, int itemIndex, int newQuantity) {
        Invoice invoice = invoices.get(invoiceId);
        if (invoice != null) {
            return invoice.updateItemQuantity(itemIndex, newQuantity);
        }
        return false;
    }

    public Invoice getInvoice(int id) {
        return invoices.get(id);
    }

    public List<Invoice> getAllInvoices() {
        return new ArrayList<>(invoices.values());
    }

    public void saveToFile(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (Invoice i : invoices.values()) {
                writer.println(i.getId() + "," + i.getCustomer().getId() + "," + i.getDate() + "," + i.getStatus());
                for (InvoiceItem item : i.getItems()) {
                    writer.println("ITEM," + item.getProduct().getId() + "," + item.getQuantity());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadFromFile(String filePath, CustomerService customerService, ProductService productService) {
        invoices.clear();
        nextId = 1;
        Invoice currentInvoice = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("ITEM,")) {
                    if (currentInvoice != null) {
                        String[] parts = line.split(",");
                        int productId = Integer.parseInt(parts[1]);
                        int quantity = Integer.parseInt(parts[2]);
                        Product product = productService.getProduct(productId);
                        if (product != null) {
                            InvoiceItem item = new InvoiceItem(product, quantity);
                            currentInvoice.addItem(item);
                        }
                    }
                } else {
                    String[] parts = line.split(",");
                    if (parts.length >= 4) {
                        int id = Integer.parseInt(parts[0]);
                        int customerId = Integer.parseInt(parts[1]);
                        // Date parsing might be complex, skip for now
                        String status = parts[3];
                        Customer customer = customerService.getCustomer(customerId);
                        if (customer != null) {
                            currentInvoice = new Invoice(id, customer);
                            currentInvoice.setStatus(status);
                            invoices.put(id, currentInvoice);
                            nextId = Math.max(nextId, id + 1);
                        }
                    }
                }
            }
        } catch (IOException e) {
            // File not found or error, start fresh
        }
    }
}