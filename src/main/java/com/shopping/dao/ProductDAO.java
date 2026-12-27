package com.shopping.dao;

import com.shopping.model.Product;
import com.shopping.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    public List<Product> findAll() throws Exception {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
            while (result.next()) products.add(map(result));
        }
        return products;
    }

    public List<Product> findAvailable() throws Exception {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products WHERE active=1 AND quantity > 0 ORDER BY id DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql); ResultSet result = statement.executeQuery()) {
            while (result.next()) products.add(map(result));
        }
        return products;
    }

    public Product findById(int id) throws Exception {
        String sql = "SELECT * FROM products WHERE id=?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) { return result.next() ? map(result) : null; }
        }
    }

    public boolean insert(Product product) throws Exception {
        String sql = "INSERT INTO products(name,description,price,category,quantity,image_url) VALUES(?,COALESCE(?,''),?,COALESCE(?,''),?,?)";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getDescription());
            statement.setBigDecimal(3, product.getPrice());
            statement.setString(4, product.getCategory());
            statement.setInt(5, product.getQuantity());
            statement.setString(6, product.getImagePath());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean update(Product product) throws Exception {
        String sql = "UPDATE products SET name=?,description=COALESCE(?,''),price=?,category=COALESCE(?,''),quantity=?,image_url=? WHERE id=?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getDescription());
            statement.setBigDecimal(3, product.getPrice());
            statement.setString(4, product.getCategory());
            statement.setInt(5, product.getQuantity());
            statement.setString(6, product.getImagePath());
            statement.setInt(7, product.getId());
            return statement.executeUpdate() == 1;
        }
    }

    public boolean delete(int id) throws Exception {
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM products WHERE id=?")) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    private Product map(ResultSet result) throws SQLException {
        Product product = new Product();
        product.setId(result.getInt("id"));
        product.setName(result.getString("name"));
        product.setDescription(result.getString("description"));
        product.setPrice(result.getBigDecimal("price"));
        product.setCategory(result.getString("category"));
        product.setQuantity(result.getInt("quantity"));
        product.setImagePath(result.getString("image_url"));
        return product;
    }
}
