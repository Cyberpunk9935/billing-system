package com.billing;

import com.billing.service.ProductService;
import com.billing.model.Product;

public class TestDB {
    public static void main(String[] args) {

        ProductService service = new ProductService();

        // ✅ Create product object
        Product p = new Product(
            0, // id auto-generated in DB
            "Mobile",
            "Samsung Phone",
            25000,
            "Electronics"
        );

        p.setInStock(true);
        p.setFeatured(false);

        // ✅ Save to DB
        service.addProduct(p);

        // ✅ Fetch and print all products
        System.out.println("\n--- Product List ---");

        for (Product prod : service.getAllProducts()) {
            System.out.println(prod.getId() + " | " + prod.getName() + " | " + prod.getPrice());
        }
    }
}