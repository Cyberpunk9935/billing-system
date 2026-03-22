package com.billing.service;

import com.billing.model.Customer;
import java.io.*;
import java.util.*;

public class CustomerService {
    private Map<Integer, Customer> customers = new HashMap<>();
    private int nextId = 1;

    public void addCustomer(int id, String name, String email, String contact, boolean isVip, boolean isActive) {
        if (id == 0) {
            id = nextId++;
        } else if (customers.containsKey(id)) {
            throw new IllegalArgumentException("Customer ID already exists.");
        } else {
            nextId = Math.max(nextId, id + 1);
        }
        Customer customer = new Customer(id, name, email, contact, isVip, isActive);
        customers.put(customer.getId(), customer);
    }

    public Customer getCustomer(int id) {
        return customers.get(id);
    }

    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customers.values());
    }

    public void updateCustomer(int id, String name, String email, String contact) {
        Customer customer = customers.get(id);
        if (customer != null) {
            customer.setName(name);
            customer.setEmail(email);
            customer.setContact(contact);
        }
    }

    public void deleteCustomer(int id) {
        customers.remove(id);
    }

    public void saveToFile(String filePath) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            for (Customer c : customers.values()) {
                writer.println(c.getId() + "," + c.getName() + "," + c.getEmail() + "," + c.getContact() + "," + c.isVip() + "," + c.isActive());
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadFromFile(String filePath) {
        customers.clear();
        nextId = 1;
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    String email = parts[2];
                    String contact = parts[3];
                    boolean isVip = Boolean.parseBoolean(parts[4]);
                    boolean isActive = Boolean.parseBoolean(parts[5]);
                    Customer customer = new Customer(id, name, email, contact, isVip, isActive);
                    customers.put(id, customer);
                    nextId = Math.max(nextId, id + 1);
                }
            }
        } catch (IOException e) {
            // File not found or error, start fresh
        }
    }
}