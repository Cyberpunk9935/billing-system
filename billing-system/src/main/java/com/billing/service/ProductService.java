package com.billing.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.billing.model.Product;
import com.billing.utils.DBConnection;

public class ProductService {

    // ✅ Add Product to Database (combo helpers)
    public void addProduct(Product product) {
        String sql = "INSERT INTO products (name, description, price, category, inStock, featured) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getName());
            stmt.setString(2, product.getDescription());
            stmt.setDouble(3, product.getPrice());
            stmt.setString(4, product.getCategory());
            stmt.setBoolean(5, product.isInStock());
            stmt.setBoolean(6, product.isFeatured());

            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    product.setId(rs.getInt(1));
                }
            }
            System.out.println("✅ Product saved to database!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void addProduct(int id, String name, String description, double price, String category, boolean inStock, boolean featured) {
        Product product = new Product(id, name, description, price, category);
        product.setInStock(inStock);
        product.setFeatured(featured);
        addProduct(product);
    }

    public Product getProduct(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Product product = new Product(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getString("category")
                    );
                    product.setInStock(rs.getBoolean("inStock"));
                    product.setFeatured(rs.getBoolean("featured"));
                    return product;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateProduct(int id, String name, String description, double price, String category) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, category = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setString(2, description);
            stmt.setDouble(3, price);
            stmt.setString(4, category);
            stmt.setInt(5, id);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void saveToFile(String filePath) {
        // No-op for DB mode (persistence handled by MySQL)
    }

    public void loadFromFile(String filePath) {
        // No-op for DB mode
    }

    // ✅ Fetch All Products from Database
    public List<Product> getAllProducts() {

        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Product product = new Product(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getString("category")
                );

                // Set additional fields
                product.setInStock(rs.getBoolean("inStock"));
                product.setFeatured(rs.getBoolean("featured"));

                products.add(product);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return products;
    }
}