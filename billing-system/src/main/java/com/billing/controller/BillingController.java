package com.billing.controller;

import com.billing.service.*;
import com.billing.model.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import javax.swing.AbstractCellEditor;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class BillingController extends JFrame {
    private CustomerService customerService;
    private ProductService productService;
    private InvoiceService invoiceService;
    private PaymentService paymentService;
    private ReportingService reportingService;
    private ExportService exportService;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JList<String> sidebarList;
    private JTextField searchField;
    private JButton notificationBtn, profileBtn, modeToggleBtn;
    private boolean isDarkMode = false;

    public BillingController() {
        customerService = new CustomerService();
        productService = new ProductService();
        invoiceService = new InvoiceService(customerService, productService);
        paymentService = new PaymentService(invoiceService);
        reportingService = new ReportingService(invoiceService, paymentService);
        exportService = new ExportService(invoiceService, paymentService, reportingService);

        // Load data
        loadData();

        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        initializeGUI();

        // Save on close
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveData();
            }
        });
    }

    private void initializeGUI() {
        setTitle("Billing & Invoicing System");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = createSidebar();
        add(sidebar, BorderLayout.WEST);

        // Top Navigation
        JPanel topNav = createTopNav();
        add(topNav, BorderLayout.NORTH);

        // Main Panel with CardLayout
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.add(createDashboardPanel(), "Dashboard");
        mainPanel.add(createCustomersPanel(), "Customers");
        mainPanel.add(createProductsPanel(), "Products");
        mainPanel.add(createInvoicesPanel(), "Invoices");
        mainPanel.add(createPaymentsPanel(), "Payments");
        mainPanel.add(createReportsPanel(), "Reports");
        mainPanel.add(createDownloadsPanel(), "Downloads");
        mainPanel.add(createSettingsPanel(), "Settings");
        add(mainPanel, BorderLayout.CENTER);

        // Sidebar selection listener
        sidebarList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String selected = sidebarList.getSelectedValue();
                if (selected != null) {
                    cardLayout.show(mainPanel, selected.replaceAll(".* ", ""));
                }
            }
        });
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(245, 250, 255));

        // Hero section resembling a landing page
        JPanel hero = new JPanel(new BorderLayout());
        hero.setBackground(new Color(42, 157, 143));
        hero.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heroTitle = new JLabel("Welcome to Billing Hub", SwingConstants.CENTER);
        heroTitle.setForeground(Color.WHITE);
        heroTitle.setFont(new Font("SansSerif", Font.BOLD, 34));

        JLabel heroSubtitle = new JLabel("Fast invoices, payments, reports and exports in one place", SwingConstants.CENTER);
        heroSubtitle.setForeground(new Color(220, 240, 238));
        heroSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 18));

        JButton heroAction = new JButton("Go to Invoices");
        heroAction.setBackground(new Color(233, 196, 106));
        heroAction.setForeground(Color.DARK_GRAY);
        heroAction.setFont(new Font("SansSerif", Font.BOLD, 16));
        heroAction.addActionListener(e -> cardLayout.show(mainPanel, "Invoices"));

        hero.add(heroTitle, BorderLayout.NORTH);
        hero.add(heroSubtitle, BorderLayout.CENTER);
        hero.add(heroAction, BorderLayout.SOUTH);

        panel.add(hero, BorderLayout.NORTH);

        // Metrics cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 14, 14));
        statsPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        statsPanel.add(createStatCard("Customers", String.valueOf(customerService.getAllCustomers().size())));
        statsPanel.add(createStatCard("Products", String.valueOf(productService.getAllProducts().size())));
        statsPanel.add(createStatCard("Invoices", String.valueOf(invoiceService.getAllInvoices().size())));
        statsPanel.add(createStatCard("Revenue", "$" + reportingService.getTotalRevenue()));

        panel.add(statsPanel, BorderLayout.CENTER);

        // Checkbox section for landing interface
        JPanel checkPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        checkPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        JCheckBox featureCheckbox = new JCheckBox("Enable landing website style interactions");
        featureCheckbox.setSelected(true);
        checkPanel.add(featureCheckbox);

        panel.add(checkPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createStatCard(String title, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createLineBorder(new Color(0, 121, 107), 2, true));
        card.setBackground(Color.WHITE);
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 26));
        valueLabel.setForeground(new Color(38, 70, 83));
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createManagementPanel(String title, String[] actions, ActionListener actionListener) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title + " Management"));

        JPanel buttonPanel = new JPanel(new GridLayout(actions.length, 1, 5, 5));
        for (String action : actions) {
            JButton btn = new JButton(action);
            btn.addActionListener(actionListener);
            buttonPanel.add(btn);
        }

        panel.add(buttonPanel, BorderLayout.CENTER);
        return panel;
    }

    private void manageCustomers() {
        String action = (String) JOptionPane.showInputDialog(this, "Choose action", "Customer Management",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"Add Customer", "View Customers", "Update Customer", "Delete Customer"}, "Add Customer");
        if (action != null) {
            switch (action) {
                case "Add Customer":
                    addCustomer();
                    break;
                case "View Customers":
                    viewCustomers();
                    break;
                case "Update Customer":
                    updateCustomer();
                    break;
                case "Delete Customer":
                    deleteCustomer();
                    break;
            }
        }
    }

    private void addCustomer() {
        JTextField idField = new JTextField();
        idField.setToolTipText("Leave empty for auto-generated ID");
        JTextField nameField = new JTextField();
        nameField.setToolTipText("Customer full name");
        JTextField emailField = new JTextField();
        emailField.setToolTipText("Customer email address");
        JTextField contactField = new JTextField();
        contactField.setToolTipText("Customer contact number");
        JCheckBox vipCheck = new JCheckBox("VIP Customer");
        vipCheck.setToolTipText("Mark as VIP for special treatment");
        JCheckBox activeCheck = new JCheckBox("Active");
        activeCheck.setSelected(true);
        activeCheck.setToolTipText("Is the customer active?");

        Object[] message = {
            "ID (optional):", idField,
            "Name:", nameField,
            "Email:", emailField,
            "Contact:", contactField,
            vipCheck,
            activeCheck
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Add Customer", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                int id = idField.getText().isEmpty() ? 0 : Integer.parseInt(idField.getText());
                String name = nameField.getText();
                String email = emailField.getText();
                String contact = contactField.getText();
                boolean isVip = vipCheck.isSelected();
                boolean isActive = activeCheck.isSelected();
                if (!name.isEmpty() && !email.isEmpty() && !contact.isEmpty() && isValidEmail(email)) {
                    customerService.addCustomer(id, name, email, contact, isVip, isActive);
                    JOptionPane.showMessageDialog(this, "Customer added.");
                } else if (!isValidEmail(email)) {
                    JOptionPane.showMessageDialog(this, "Invalid email format.");
                } else {
                    JOptionPane.showMessageDialog(this, "All fields except ID are required.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid ID format.");
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void viewCustomers() {
        List<Customer> customers = customerService.getAllCustomers();
        StringBuilder sb = new StringBuilder();
        for (Customer c : customers) {
            sb.append(c.toString()).append("\n");
        }
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Customers", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateCustomer() {
        String idStr = JOptionPane.showInputDialog(this, "Enter customer ID:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                JTextField nameField = new JTextField();
                JTextField emailField = new JTextField();
                JTextField contactField = new JTextField();
                Object[] message = {
                    "Name:", nameField,
                    "Email:", emailField,
                    "Contact:", contactField
                };
                int option = JOptionPane.showConfirmDialog(this, message, "Update Customer", JOptionPane.OK_CANCEL_OPTION);
                if (option == JOptionPane.OK_OPTION) {
                    String name = nameField.getText();
                    String email = emailField.getText();
                    String contact = contactField.getText();
                    if (!name.isEmpty() && !email.isEmpty() && !contact.isEmpty() && isValidEmail(email)) {
                        customerService.updateCustomer(id, name, email, contact);
                        JOptionPane.showMessageDialog(this, "Customer updated.");
                    } else if (!isValidEmail(email)) {
                        JOptionPane.showMessageDialog(this, "Invalid email format.");
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid ID.");
            }
        }
    }

    private void deleteCustomer() {
        String idStr = JOptionPane.showInputDialog(this, "Enter customer ID:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                customerService.deleteCustomer(id);
                JOptionPane.showMessageDialog(this, "Customer deleted.");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid ID.");
            }
        }
    }

    private void manageProducts() {
        String action = (String) JOptionPane.showInputDialog(this, "Choose action", "Product Management",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"Add Product", "View Products", "Update Product", "Delete Product"}, "Add Product");
        if (action != null) {
            switch (action) {
                case "Add Product":
                    addProduct();
                    break;
                case "View Products":
                    viewProducts();
                    break;
                case "Update Product":
                    updateProduct();
                    break;
                case "Delete Product":
                    deleteProduct();
                    break;
            }
        }
    }

    private void addProduct() {
        JTextField idField = new JTextField();
        idField.setToolTipText("Leave empty for auto-generated ID");
        JTextField nameField = new JTextField();
        nameField.setToolTipText("Product name");
        JTextField descField = new JTextField();
        descField.setToolTipText("Product description");
        JTextField priceField = new JTextField();
        priceField.setToolTipText("Product price");
        JComboBox<String> categoryCombo = new JComboBox<>(new String[]{"Electronics", "Clothing", "Books", "Home", "Sports", "Other"});
        categoryCombo.setToolTipText("Select product category");
        JCheckBox inStockCheck = new JCheckBox("In Stock");
        inStockCheck.setSelected(true);
        inStockCheck.setToolTipText("Is the product in stock?");
        JCheckBox featuredCheck = new JCheckBox("Featured Product");
        featuredCheck.setToolTipText("Mark as featured");

        Object[] message = {
            "ID (optional):", idField,
            "Name:", nameField,
            "Description:", descField,
            "Price:", priceField,
            "Category:", categoryCombo,
            inStockCheck,
            featuredCheck
        };
        int option = JOptionPane.showConfirmDialog(this, message, "Add Product", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                int id = idField.getText().isEmpty() ? 0 : Integer.parseInt(idField.getText());
                String name = nameField.getText();
                String desc = descField.getText();
                String priceStr = priceField.getText();
                String category = (String) categoryCombo.getSelectedItem();
                boolean inStock = inStockCheck.isSelected();
                boolean featured = featuredCheck.isSelected();
                if (!name.isEmpty() && !desc.isEmpty() && !priceStr.isEmpty() && category != null) {
                    double price = Double.parseDouble(priceStr);
                    productService.addProduct(id, name, desc, price, category, inStock, featured);
                    JOptionPane.showMessageDialog(this, "Product added.");
                } else {
                    JOptionPane.showMessageDialog(this, "All fields except ID are required.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid ID or price format.");
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }
    }

    private void viewProducts() {
        List<Product> products = productService.getAllProducts();
        StringBuilder sb = new StringBuilder();
        for (Product p : products) {
            sb.append(p.toString()).append("\n");
        }
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Products", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateProduct() {
        String idStr = JOptionPane.showInputDialog(this, "Enter product ID:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                JTextField nameField = new JTextField();
                JTextField descField = new JTextField();
                JTextField priceField = new JTextField();
                JTextField categoryField = new JTextField();
                Object[] message = {
                    "Name:", nameField,
                    "Description:", descField,
                    "Price:", priceField,
                    "Category:", categoryField
                };
                int option = JOptionPane.showConfirmDialog(this, message, "Update Product", JOptionPane.OK_CANCEL_OPTION);
                if (option == JOptionPane.OK_OPTION) {
                    String name = nameField.getText();
                    String desc = descField.getText();
                    String priceStr = priceField.getText();
                    String category = categoryField.getText();
                    if (!name.isEmpty() && !desc.isEmpty() && !priceStr.isEmpty() && !category.isEmpty()) {
                        double price = Double.parseDouble(priceStr);
                        productService.updateProduct(id, name, desc, price, category);
                        JOptionPane.showMessageDialog(this, "Product updated.");
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid ID or price.");
            }
        }
    }

    private void deleteProduct() {
        String idStr = JOptionPane.showInputDialog(this, "Enter product ID:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                productService.deleteProduct(id);
                JOptionPane.showMessageDialog(this, "Product deleted.");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid ID.");
            }
        }
    }

    private void manageInvoices() {
        String action = (String) JOptionPane.showInputDialog(this, "Choose action", "Invoice Management",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"Create Invoice", "Add Item to Invoice", "View Invoices"}, "Create Invoice");
        if (action != null) {
            switch (action) {
                case "Create Invoice":
                    createInvoice();
                    break;
                case "Add Item to Invoice":
                    addItemToInvoice();
                    break;
                case "View Invoices":
                    viewInvoices();
                    break;
            }
        }
    }

    private void createInvoice() {
        String custIdStr = JOptionPane.showInputDialog(this, "Enter customer ID:");
        if (custIdStr != null) {
            try {
                int custId = Integer.parseInt(custIdStr);
                Invoice invoice = invoiceService.createInvoice(custId);
                if (invoice != null) {
                    JOptionPane.showMessageDialog(this, "Invoice created with ID: " + invoice.getId());
                } else {
                    JOptionPane.showMessageDialog(this, "Customer not found.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid ID.");
            }
        }
    }

    private void addItemToInvoice() {
        String invIdStr = JOptionPane.showInputDialog(this, "Enter invoice ID:");
        String prodIdStr = JOptionPane.showInputDialog(this, "Enter product ID:");
        String qtyStr = JOptionPane.showInputDialog(this, "Enter quantity:");
        if (invIdStr != null && prodIdStr != null && qtyStr != null) {
            try {
                int invId = Integer.parseInt(invIdStr);
                int prodId = Integer.parseInt(prodIdStr);
                int qty = Integer.parseInt(qtyStr);
                invoiceService.addItemToInvoice(invId, prodId, qty);
                JOptionPane.showMessageDialog(this, "Item added.");
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid IDs or quantity.");
            }
        }
    }

    private void viewInvoices() {
        List<Invoice> invoices = invoiceService.getAllInvoices();
        StringBuilder sb = new StringBuilder();
        for (Invoice i : invoices) {
            sb.append(i.toString()).append("\n");
        }
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Invoices", JOptionPane.INFORMATION_MESSAGE);
    }

    private void recordPayment() {
        String invIdStr = JOptionPane.showInputDialog(this, "Enter invoice ID:");
        String amtStr = JOptionPane.showInputDialog(this, "Enter amount:");
        String[] methods = {"Cash", "Online", "Banking", "Card"};
        String method = (String) JOptionPane.showInputDialog(this, "Select payment method:", "Payment Method",
                JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
        if (invIdStr != null && amtStr != null && method != null) {
            try {
                int invId = Integer.parseInt(invIdStr);
                double amt = Double.parseDouble(amtStr);
                Payment payment = paymentService.recordPayment(invId, amt, method);
                if (payment != null) {
                    JOptionPane.showMessageDialog(this, "Payment recorded.");
                } else {
                    JOptionPane.showMessageDialog(this, "Invoice not found.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid ID or amount.");
            }
        }
    }

    private void viewInvoiceDetails(int invoiceId) {
        Invoice invoice = invoiceService.getInvoice(invoiceId);
        if (invoice == null) {
            JOptionPane.showMessageDialog(this, "Invoice not found.");
            return;
        }

        JDialog dialog = new JDialog(this, "Invoice Details - ID: " + invoiceId, true);
        dialog.setSize(600, 400);
        dialog.setLayout(new BorderLayout());

        // Invoice info
        JPanel infoPanel = new JPanel(new GridLayout(0, 2));
        infoPanel.add(new JLabel("Customer:"));
        infoPanel.add(new JLabel(invoice.getCustomer().getName()));
        infoPanel.add(new JLabel("Date:"));
        infoPanel.add(new JLabel(invoice.getDate().toString()));
        infoPanel.add(new JLabel("Subtotal:"));
        infoPanel.add(new JLabel("$" + invoice.getSubtotal()));
        infoPanel.add(new JLabel("Tax:"));
        infoPanel.add(new JLabel("$" + invoice.getTax()));
        infoPanel.add(new JLabel("Total:"));
        infoPanel.add(new JLabel("$" + invoice.getTotal()));
        infoPanel.add(new JLabel("Status:"));
        infoPanel.add(new JLabel(invoice.getStatus()));
        double totalPaid = paymentService.getTotalPaidForInvoice(invoiceId);
        double remaining = paymentService.getRemainingForInvoice(invoiceId);
        infoPanel.add(new JLabel("Total Paid:"));
        infoPanel.add(new JLabel("$" + totalPaid));
        infoPanel.add(new JLabel("Remaining:"));
        infoPanel.add(new JLabel("$" + remaining));

        dialog.add(infoPanel, BorderLayout.NORTH);

        // Items table
        String[] itemColumns = {"Product", "Quantity", "Unit Price", "Total"};
        DefaultTableModel itemModel = new DefaultTableModel(itemColumns, 0);
        for (InvoiceItem item : invoice.getItems()) {
            itemModel.addRow(new Object[]{
                item.getProduct().getName(),
                item.getQuantity(),
                item.getProduct().getPrice(),
                item.getQuantity() * item.getProduct().getPrice()
            });
        }
        JTable itemTable = new JTable(itemModel);
        JScrollPane itemScroll = new JScrollPane(itemTable);
        dialog.add(itemScroll, BorderLayout.CENTER);

        // Buttons for actions
        JPanel actionPanel = new JPanel(new FlowLayout());
        JButton editItemBtn = new JButton("Edit Item");
        JButton removeItemBtn = new JButton("Remove Item");
        JButton recordPaymentBtn = new JButton("Record Payment");
        JButton exportBtn = new JButton("Export Invoice");
        JButton closeBtn = new JButton("Close");

        editItemBtn.addActionListener(e -> {
            int selectedRow = itemTable.getSelectedRow();
            if (selectedRow >= 0) {
                String qtyStr = JOptionPane.showInputDialog(dialog, "Enter new quantity:");
                if (qtyStr != null) {
                    try {
                        int newQty = Integer.parseInt(qtyStr);
                        if (invoiceService.updateItemQuantity(invoiceId, selectedRow, newQty)) {
                            // Refresh table
                            Invoice updated = invoiceService.getInvoice(invoiceId);
                            itemModel.setRowCount(0);
                            for (InvoiceItem item : updated.getItems()) {
                                itemModel.addRow(new Object[]{
                                    item.getProduct().getName(),
                                    item.getQuantity(),
                                    item.getProduct().getPrice(),
                                    item.getQuantity() * item.getProduct().getPrice()
                                });
                            }
                            // Refresh info
                            double newTotalPaid = paymentService.getTotalPaidForInvoice(invoiceId);
                            double newRemaining = paymentService.getRemainingForInvoice(invoiceId);
                            ((JLabel)infoPanel.getComponent(6)).setText("Total Paid: $" + newTotalPaid);
                            ((JLabel)infoPanel.getComponent(8)).setText("Remaining: $" + newRemaining);
                            ((JLabel)infoPanel.getComponent(4)).setText("Total: $" + updated.getTotal());
                            ((JLabel)infoPanel.getComponent(2)).setText("Subtotal: $" + updated.getSubtotal());
                            ((JLabel)infoPanel.getComponent(3)).setText("Tax: $" + updated.getTax());
                            dialog.revalidate();
                            JOptionPane.showMessageDialog(dialog, "Item updated.");
                        } else {
                            JOptionPane.showMessageDialog(dialog, "Invalid quantity.");
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(dialog, "Invalid number.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Select an item to edit.");
            }
        });

        removeItemBtn.addActionListener(e -> {
            int selectedRow = itemTable.getSelectedRow();
            if (selectedRow >= 0) {
                int confirm = JOptionPane.showConfirmDialog(dialog, "Remove this item?", "Confirm", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (invoiceService.removeItemFromInvoice(invoiceId, selectedRow)) {
                        // Refresh table
                        Invoice updated = invoiceService.getInvoice(invoiceId);
                        itemModel.setRowCount(0);
                        for (InvoiceItem item : updated.getItems()) {
                            itemModel.addRow(new Object[]{
                                item.getProduct().getName(),
                                item.getQuantity(),
                                item.getProduct().getPrice(),
                                item.getQuantity() * item.getProduct().getPrice()
                            });
                        }
                        // Refresh info
                        double newTotalPaid = paymentService.getTotalPaidForInvoice(invoiceId);
                        double newRemaining = paymentService.getRemainingForInvoice(invoiceId);
                        ((JLabel)infoPanel.getComponent(6)).setText("Total Paid: $" + newTotalPaid);
                        ((JLabel)infoPanel.getComponent(8)).setText("Remaining: $" + newRemaining);
                        ((JLabel)infoPanel.getComponent(4)).setText("Total: $" + updated.getTotal());
                        ((JLabel)infoPanel.getComponent(2)).setText("Subtotal: $" + updated.getSubtotal());
                        ((JLabel)infoPanel.getComponent(3)).setText("Tax: $" + updated.getTax());
                        dialog.revalidate();
                        JOptionPane.showMessageDialog(dialog, "Item removed.");
                    } else {
                        JOptionPane.showMessageDialog(dialog, "Failed to remove item.");
                    }
                }
            } else {
                JOptionPane.showMessageDialog(dialog, "Select an item to remove.");
            }
        });

        recordPaymentBtn.addActionListener(e -> {
            recordPaymentForInvoice(invoiceId);
            // Refresh remaining
            double newTotalPaid = paymentService.getTotalPaidForInvoice(invoiceId);
            double newRemaining = paymentService.getRemainingForInvoice(invoiceId);
            ((JLabel)infoPanel.getComponent(6)).setText("Total Paid: $" + newTotalPaid);
            ((JLabel)infoPanel.getComponent(8)).setText("Remaining: $" + newRemaining);
            String newStatus = invoiceService.getInvoice(invoiceId).getStatus();
            ((JLabel)infoPanel.getComponent(5)).setText("Status: " + newStatus);
            dialog.revalidate();
        });

        exportBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Export Invoice");
            chooser.setSelectedFile(new java.io.File("invoice_" + invoiceId + ".txt"));
            if (chooser.showSaveDialog(dialog) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                exportService.exportInvoiceToFile(invoiceId, file.getAbsolutePath());
                JOptionPane.showMessageDialog(dialog, "Invoice exported.");
            }
        });

        closeBtn.addActionListener(e -> dialog.dispose());

        actionPanel.add(editItemBtn);
        actionPanel.add(removeItemBtn);
        actionPanel.add(recordPaymentBtn);
        actionPanel.add(exportBtn);
        actionPanel.add(closeBtn);
        dialog.add(actionPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void addItemToInvoiceFromTable(int invoiceId) {
        List<Product> products = productService.getAllProducts();
        if (products.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No products available.");
            return;
        }

        JComboBox<Product> productCombo = new JComboBox<>();
        for (Product p : products) {
            productCombo.addItem(p);
        }
        productCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Product) {
                    Product p = (Product) value;
                    setText(p.getName() + " - $" + p.getPrice());
                }
                return this;
            }
        });

        JTextField qtyField = new JTextField(5);

        JPanel panel = new JPanel(new GridLayout(0, 2));
        panel.add(new JLabel("Select Product:"));
        panel.add(productCombo);
        panel.add(new JLabel("Quantity:"));
        panel.add(qtyField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Item to Invoice", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Product selected = (Product) productCombo.getSelectedItem();
            String qtyStr = qtyField.getText();
            if (selected != null && !qtyStr.isEmpty()) {
                try {
                    int qty = Integer.parseInt(qtyStr);
                    invoiceService.addItemToInvoice(invoiceId, selected.getId(), qty);
                    JOptionPane.showMessageDialog(this, "Item added to invoice.");
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Invalid quantity.");
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a product and enter quantity.");
            }
        }
    }

    private void managePayments() {
        String action = (String) JOptionPane.showInputDialog(this, "Choose action", "Payment Management",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"Record Payment", "View Payments"}, "Record Payment");
        if (action != null) {
            switch (action) {
                case "Record Payment":
                    recordPayment();
                    break;
                case "View Payments":
                    viewPayments();
                    break;
            }
        }
    }

    private void recordPaymentForInvoice(int invoiceId) {
        String amtStr = JOptionPane.showInputDialog(this, "Enter payment amount:");
        String[] methods = {"Cash", "Online", "Banking", "Card"};
        String method = (String) JOptionPane.showInputDialog(this, "Select payment method:", "Payment Method",
                JOptionPane.QUESTION_MESSAGE, null, methods, methods[0]);
        if (amtStr != null && method != null) {
            try {
                double amt = Double.parseDouble(amtStr);
                Payment payment = paymentService.recordPayment(invoiceId, amt, method);
                if (payment != null) {
                    JOptionPane.showMessageDialog(this, "Payment recorded.");
                } else {
                    JOptionPane.showMessageDialog(this, "Invoice not found.");
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid amount.");
            }
        }
    }

    private void viewPayments() {
        List<Payment> payments = paymentService.getAllPayments();
        StringBuilder sb = new StringBuilder();
        for (Payment p : payments) {
            sb.append(p.toString()).append("\n");
        }
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Payments", JOptionPane.INFORMATION_MESSAGE);
    }

    private void generateReports() {
        String report = reportingService.generateReport();
        JTextArea textArea = new JTextArea(report);
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        JOptionPane.showMessageDialog(this, scrollPane, "Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void exportData() {
        String action = (String) JOptionPane.showInputDialog(this, "Choose action", "Export Data",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"Export Invoice", "Export Report", "Export Payments"}, "Export Invoice");
        if (action != null) {
            String path = JOptionPane.showInputDialog(this, "Enter file path:");
            if (path != null) {
                switch (action) {
                    case "Export Invoice":
                        String idStr = JOptionPane.showInputDialog(this, "Enter invoice ID:");
                        if (idStr != null) {
                            try {
                                int id = Integer.parseInt(idStr);
                                exportService.exportInvoiceToFile(id, path);
                                JOptionPane.showMessageDialog(this, "Invoice exported.");
                            } catch (NumberFormatException e) {
                                JOptionPane.showMessageDialog(this, "Invalid ID.");
                            }
                        }
                        break;
                    case "Export Report":
                        exportService.exportReportToFile(path);
                        JOptionPane.showMessageDialog(this, "Report exported.");
                        break;
                    case "Export Payments":
                        exportService.exportPaymentsToFile(path);
                        JOptionPane.showMessageDialog(this, "Payments exported.");
                        break;
                }
            }
        }
    }

    private JPanel createSidebar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setPreferredSize(new Dimension(200, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Navigation"));

        String[] items = {"🏠 Dashboard", "👥 Customers", "📦 Products", "🧾 Invoices", "💳 Payments", "📊 Reports", "📥 Downloads", "⚙️ Settings"};
        sidebarList = new JList<>(items);
        sidebarList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sidebarList.setSelectedIndex(0);
        JScrollPane scrollPane = new JScrollPane(sidebarList);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTopNav() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Search bar
        searchField = new JTextField("🔍 Search...");
        searchField.setPreferredSize(new Dimension(300, 30));
        panel.add(searchField, BorderLayout.WEST);

        // Right side buttons
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        notificationBtn = new JButton("🔔");
        profileBtn = new JButton("👤");
        modeToggleBtn = new JButton("🌙");
        rightPanel.add(notificationBtn);
        rightPanel.add(profileBtn);
        rightPanel.add(modeToggleBtn);
        panel.add(rightPanel, BorderLayout.EAST);

        modeToggleBtn.addActionListener(e -> toggleDarkMode());

        return panel;
    }

    private JPanel createCustomersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Customer Management"));

        JButton addBtn = new JButton("Add Customer");
        JButton viewBtn = new JButton("View Customers");
        JButton updateBtn = new JButton("Update Customer");
        JButton deleteBtn = new JButton("Delete Customer");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        panel.add(buttonPanel, BorderLayout.NORTH);

        // Table for customers
        String[] columns = {"ID", "Name", "Email", "Contact", "VIP", "Active"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Populate table
        refreshCustomerTable(model);

        addBtn.addActionListener(e -> {
            addCustomer();
            refreshCustomerTable(model);
        });
        viewBtn.addActionListener(e -> refreshCustomerTable(model));
        updateBtn.addActionListener(e -> {
            updateCustomer();
            refreshCustomerTable(model);
        });
        deleteBtn.addActionListener(e -> {
            deleteCustomer();
            refreshCustomerTable(model);
        });

        return panel;
    }

    private void refreshCustomerTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Customer c : customerService.getAllCustomers()) {
            model.addRow(new Object[]{c.getId(), c.getName(), c.getEmail(), c.getContact(), c.isVip(), c.isActive()});
        }
    }

    private JPanel createProductsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Product Management"));

        JButton addBtn = new JButton("Add Product");
        JButton viewBtn = new JButton("View Products");
        JButton updateBtn = new JButton("Update Product");
        JButton deleteBtn = new JButton("Delete Product");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        panel.add(buttonPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Name", "Description", "Price", "Category", "In Stock", "Featured"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        refreshProductTable(model);

        addBtn.addActionListener(e -> {
            addProduct();
            refreshProductTable(model);
        });
        viewBtn.addActionListener(e -> refreshProductTable(model));
        updateBtn.addActionListener(e -> {
            updateProduct();
            refreshProductTable(model);
        });
        deleteBtn.addActionListener(e -> {
            deleteProduct();
            refreshProductTable(model);
        });

        return panel;
    }

    private void refreshProductTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Product p : productService.getAllProducts()) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getCategory(), p.isInStock(), p.isFeatured()});
        }
    }

    private JPanel createInvoicesPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Invoice Management"));

        JButton createBtn = new JButton("Create Invoice");
        JButton addItemBtn = new JButton("Add Item to Invoice");
        JButton viewBtn = new JButton("View Invoices");
        JButton downloadBtn = new JButton("Download Selected");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(createBtn);
        buttonPanel.add(addItemBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(downloadBtn);
        panel.add(buttonPanel, BorderLayout.NORTH);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search by Customer or ID:"));
        JTextField searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        panel.add(searchPanel, BorderLayout.SOUTH);

        String[] columns = {"Select", "ID", "Customer", "Date", "Total", "Status", "Add Item"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Boolean.class : Object.class;
            }

            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        JTable table = new JTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        refreshInvoiceTable(model);

        // Add Item button
        Action addItemAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int row = Integer.parseInt(e.getActionCommand());
                int invoiceId = (Integer) model.getValueAt(row, 1);
                addItemToInvoiceFromTable(invoiceId);
            }
        };
        new ButtonColumn(table, addItemAction, 6);

        searchBtn.addActionListener(e -> filterInvoices(model, searchField.getText()));
        searchField.addActionListener(e -> filterInvoices(model, searchField.getText())); // Enter key

        createBtn.addActionListener(e -> {
            createInvoice();
            refreshInvoiceTable(model);
        });
        addItemBtn.addActionListener(e -> {
            addItemToInvoice();
            refreshInvoiceTable(model);
        });
        viewBtn.addActionListener(e -> refreshInvoiceTable(model));

        downloadBtn.addActionListener(e -> {
            int rows = model.getRowCount();
            boolean anySelected = false;
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Download Invoice");
            chooser.setSelectedFile(new java.io.File("invoice.txt"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                String baseName = file.getName();
                int dot = baseName.lastIndexOf('.');
                String withoutExt = dot >= 0 ? baseName.substring(0, dot) : baseName;
                String extension = dot >= 0 ? baseName.substring(dot) : "";

                for (int i = 0; i < rows; i++) {
                    Boolean selected = (Boolean) model.getValueAt(i, 0);
                    if (Boolean.TRUE.equals(selected)) {
                        anySelected = true;
                        int invoiceId = (Integer) model.getValueAt(i, 1);
                        String path = file.getAbsolutePath();
                        if (rows > 1) {
                            String composedName = withoutExt + "_" + invoiceId + extension;
                            path = new java.io.File(file.getParentFile(), composedName).getAbsolutePath();
                        }
                        exportService.exportInvoiceToFile(invoiceId, path);
                    }
                }
                if (anySelected) {
                    JOptionPane.showMessageDialog(this, "Selected invoice(s) downloaded.");
                } else {
                    JOptionPane.showMessageDialog(this, "No invoices selected.");
                }
            }
        });

        return panel;
    }

    private void filterInvoices(DefaultTableModel model, String query) {
        model.setRowCount(0);
        List<Invoice> allInvoices = invoiceService.getAllInvoices();
        for (Invoice i : allInvoices) {
            boolean matches = query.isEmpty() ||
                String.valueOf(i.getId()).contains(query) ||
                i.getCustomer().getName().toLowerCase().contains(query.toLowerCase());
            if (matches) {
                model.addRow(new Object[]{false, i.getId(), i.getCustomer().getName(), i.getDate().toString(), i.getTotal(), i.getStatus(), "View", "Add Item"});
            }
        }
    }

    private void refreshInvoiceTable(DefaultTableModel model) {
        filterInvoices(model, "");
    }

    private JPanel createPaymentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Payment Management"));

        JButton recordBtn = new JButton("Record Payment");
        JButton viewBtn = new JButton("View Payments");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(recordBtn);
        buttonPanel.add(viewBtn);
        panel.add(buttonPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Invoice ID", "Amount", "Method", "Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        JTable table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        refreshPaymentTable(model);

        recordBtn.addActionListener(e -> {
            recordPayment();
            refreshPaymentTable(model);
        });
        viewBtn.addActionListener(e -> refreshPaymentTable(model));

        return panel;
    }

    private void refreshPaymentTable(DefaultTableModel model) {
        model.setRowCount(0);
        for (Payment p : paymentService.getAllPayments()) {
            model.addRow(new Object[]{p.getId(), p.getInvoice().getId(), p.getAmount(), p.getMethod(), p.getDate().toString()});
        }
    }

    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Reports"));

        JButton generateBtn = new JButton("Generate Report");
        panel.add(generateBtn, BorderLayout.NORTH);

        JTextArea reportArea = new JTextArea();
        reportArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(reportArea);
        panel.add(scrollPane, BorderLayout.CENTER);

        generateBtn.addActionListener(e -> reportArea.setText(reportingService.generateReport()));

        return panel;
    }

    private JPanel createDownloadsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Downloads & Export"));

        JButton exportInvoiceBtn = new JButton("Export Invoice");
        JButton exportReportBtn = new JButton("Export Report");
        JButton exportPaymentsBtn = new JButton("Export Payments");

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(exportInvoiceBtn);
        buttonPanel.add(exportReportBtn);
        buttonPanel.add(exportPaymentsBtn);
        panel.add(buttonPanel, BorderLayout.CENTER);

        exportInvoiceBtn.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(this, "Enter invoice ID:");
            if (idStr != null) {
                try {
                    int id = Integer.parseInt(idStr);
                    JFileChooser chooser = new JFileChooser();
                    chooser.setDialogTitle("Download Invoice");
                    chooser.setSelectedFile(new java.io.File("invoice_" + id + ".txt"));
                    if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                        java.io.File file = chooser.getSelectedFile();
                        exportService.exportInvoiceToFile(id, file.getAbsolutePath());
                        JOptionPane.showMessageDialog(this, "Invoice downloaded.");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid ID.");
                }
            }
        });

        exportReportBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Download Report");
            chooser.setSelectedFile(new java.io.File("report.txt"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                exportService.exportReportToFile(file.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Report downloaded.");
            }
        });

        exportPaymentsBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Download Payments");
            chooser.setSelectedFile(new java.io.File("payments.txt"));
            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                java.io.File file = chooser.getSelectedFile();
                exportService.exportPaymentsToFile(file.getAbsolutePath());
                JOptionPane.showMessageDialog(this, "Payments downloaded.");
            }
        });

        return panel;
    }

    private JPanel createSettingsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Settings"));
        JLabel label = new JLabel("Settings panel - Placeholder", SwingConstants.CENTER);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private void toggleDarkMode() {
        isDarkMode = !isDarkMode;
        if (isDarkMode) {
            modeToggleBtn.setText("☀️");
            setBackground(Color.DARK_GRAY);
            getContentPane().setBackground(Color.DARK_GRAY);
            // Update panels
            updatePanelColors(getContentPane(), Color.DARK_GRAY, Color.WHITE);
        } else {
            modeToggleBtn.setText("🌙");
            setBackground(Color.WHITE);
            getContentPane().setBackground(Color.WHITE);
            updatePanelColors(getContentPane(), Color.WHITE, Color.BLACK);
        }
        repaint();
    }

    private void updatePanelColors(Container container, Color bg, Color fg) {
        for (Component c : container.getComponents()) {
            if (c instanceof JPanel) {
                c.setBackground(bg);
                c.setForeground(fg);
                updatePanelColors((Container) c, bg, fg);
            } else if (c instanceof JLabel || c instanceof JButton) {
                c.setBackground(bg);
                c.setForeground(fg);
            }
        }
    }

    private void loadData() {
        new java.io.File("data").mkdirs();
        customerService.loadFromFile("data/customers.txt");
        productService.loadFromFile("data/products.txt");
        invoiceService.loadFromFile("data/invoices.txt", customerService, productService);
        paymentService.loadFromFile("data/payments.txt", invoiceService);
    }

    private void saveData() {
        new java.io.File("data").mkdirs();
        customerService.saveToFile("data/customers.txt");
        productService.saveToFile("data/products.txt");
        invoiceService.saveToFile("data/invoices.txt");
        paymentService.saveToFile("data/payments.txt");
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
        return email.matches(emailRegex);
    }

    // ButtonColumn class for table buttons
    public class ButtonColumn extends AbstractCellEditor implements TableCellRenderer, TableCellEditor, ActionListener {
        private JTable table;
        private Action action;
        private JButton renderButton;
        private JButton editButton;
        private Object editorValue;
        private boolean isButtonColumnEditor;

        public ButtonColumn(JTable table, Action action, int column) {
            this.table = table;
            this.action = action;
            renderButton = new JButton();
            editButton = new JButton();
            editButton.setFocusPainted(false);
            editButton.addActionListener(this);
            TableColumnModel columnModel = table.getColumnModel();
            columnModel.getColumn(column).setCellRenderer(this);
            columnModel.getColumn(column).setCellEditor(this);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                renderButton.setForeground(table.getSelectionForeground());
                renderButton.setBackground(table.getSelectionBackground());
            } else {
                renderButton.setForeground(table.getForeground());
                renderButton.setBackground(UIManager.getColor("Button.background"));
            }
            renderButton.setText((value == null) ? "" : value.toString());
            return renderButton;
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            editorValue = value;
            editButton.setText((value == null) ? "" : value.toString());
            return editButton;
        }

        @Override
        public Object getCellEditorValue() {
            return editorValue;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            int row = table.convertRowIndexToModel(table.getEditingRow());
            fireEditingStopped();
            ActionEvent event = new ActionEvent(table, ActionEvent.ACTION_PERFORMED, "" + row);
            action.actionPerformed(event);
        }
    }
}