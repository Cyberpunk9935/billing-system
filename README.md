# billing-system
Billing &amp; Invoicing System built using Java and MySQL with JDBC integration for managing products, customers, invoices, and payments.
# Billing & Invoicing System

A professional SaaS-style GUI-based billing and invoicing system built in Java using Swing with Nimbus look and feel, sidebar navigation, top bar, dashboard metrics, and table-based management.

## Features

- **Sidebar Navigation**: Icon-based menu for Dashboard, Customers, Products, Invoices, Payments, Reports, Downloads, Settings
- **Top Navigation Bar**: Search bar, notifications, user profile, dark/light mode toggle
- **Dashboard Overview**: Metric cards for revenue, invoices, payments; analytics placeholders; quick action buttons
- **Management Panels**: Table-based views for customers, products, invoices, payments with CRUD operations
- **Reports & Exports**: Generate reports and export to files
- Customer Management: Add, view, update, delete customers
- Product Management: Add, view, update, delete products/services
- Invoice Management: Create invoices, add items, view in table
- Payment Management: Record payments, view in table
- Reporting: Generate financial reports
- Export: Export invoices, reports, and payment history to text files

## Architecture

- **Model Layer**: Entities (Customer, Product, Invoice, etc.)
- **Service Layer**: Business logic (CustomerService, InvoiceService, etc.)
- **Controller Layer**: GUI interaction (BillingController with Swing sidebar, cards, tables, dialogs)

## UI Design Highlights

- **Layout**: BorderLayout with sidebar (West), top nav (North), main content (Center)
- **Navigation**: JList in sidebar with CardLayout for switching panels
- **Dashboard**: Grid of metric cards, analytics sections, quick actions
- **Tables**: JTable for displaying and managing data
- **Dialogs**: Form-based input dialogs for user-friendly data entry
- **Icons**: Unicode emojis for visual elements
- **Styling**: Nimbus L&F, borders, colors for professional look

## How to Run

1. Compile: `javac -d . src/main/java/com/billing/*.java src/main/java/com/billing/model/*.java src/main/java/com/billing/service/*.java src/main/java/com/billing/controller/*.java`
2. Run: `java com.billing.Main`

## Usage

- Use the sidebar to navigate between sections.
- Dashboard shows key metrics and quick actions.
- Each management section has buttons for operations and tables for data.
- Use dialogs for adding/updating data.
- Export data to files in the `data/` directory.

## Future Enhancements

- Add actual charts with JFreeChart library
- Implement dark mode toggle
- Add filters and search functionality
- Database persistence
- PDF generation with charts
- Web-based version with Spring Boot
