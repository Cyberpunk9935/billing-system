package com.billing;

import com.billing.controller.BillingController;

public class Main {
    public static void main(String[] args) {
        System.out.println("Billing System Started 🚀");
        BillingController controller = new BillingController();
        controller.setVisible(true);
    }
}