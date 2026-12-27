package com.shopping.dao;

import com.shopping.model.CartItem;
import com.shopping.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    public void addItem(int userId, int productId, int quantity) throws Exception {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int stock;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT quantity FROM products WHERE id=? AND active=1 FOR UPDATE")) {
                    statement.setInt(1, productId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("This product is no longer available.");
                        stock = result.getInt("quantity");
                    }
                }

                Integer existingQuantity = null;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT quantity FROM cart_items WHERE user_id=? AND product_id=? FOR UPDATE")) {
                    statement.setInt(1, userId);
                    statement.setInt(2, productId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (result.next()) existingQuantity = result.getInt("quantity");
                    }
                }

                long requestedQuantity = (long) quantity + (existingQuantity == null ? 0 : existingQuantity);
                if (requestedQuantity > stock) throw new IllegalArgumentException("Requested quantity exceeds available stock.");
                String sql = existingQuantity == null
                        ? "INSERT INTO cart_items(user_id,product_id,quantity) VALUES(?,?,?)"
                        : "UPDATE cart_items SET quantity=? WHERE user_id=? AND product_id=?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    if (existingQuantity == null) {
                        statement.setInt(1, userId);
                        statement.setInt(2, productId);
                        statement.setInt(3, (int) requestedQuantity);
                    } else {
                        statement.setInt(1, (int) requestedQuantity);
                        statement.setInt(2, userId);
                        statement.setInt(3, productId);
                    }
                    statement.executeUpdate();
                }
                connection.commit();
            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public List<CartItem> findByUser(int userId) throws Exception {
        List<CartItem> items = new ArrayList<>();
        String sql = "SELECT c.id,c.product_id,c.quantity,p.name,p.price,p.image_url AS image_path FROM cart_items c JOIN products p ON c.product_id=p.id WHERE c.user_id=?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    CartItem item = new CartItem();
                    item.setId(result.getInt("id"));
                    item.setProductId(result.getInt("product_id"));
                    item.setQuantity(result.getInt("quantity"));
                    item.setProductName(result.getString("name"));
                    item.setPrice(result.getBigDecimal("price"));
                    item.setImagePath(result.getString("image_path"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    public void updateQuantity(int userId, int cartItemId, int quantity) throws Exception {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int stock;
                try (PreparedStatement statement = connection.prepareStatement(
                        "SELECT p.quantity FROM cart_items c JOIN products p ON p.id=c.product_id " +
                                "WHERE c.id=? AND c.user_id=? AND p.active=1 FOR UPDATE")) {
                    statement.setInt(1, cartItemId);
                    statement.setInt(2, userId);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new IllegalArgumentException("Cart item not found.");
                        stock = result.getInt("quantity");
                    }
                }
                if (quantity > stock) throw new IllegalArgumentException("Requested quantity exceeds available stock.");
                try (PreparedStatement statement = connection.prepareStatement(
                        "UPDATE cart_items SET quantity=? WHERE id=? AND user_id=?")) {
                    statement.setInt(1, quantity);
                    statement.setInt(2, cartItemId);
                    statement.setInt(3, userId);
                    if (statement.executeUpdate() != 1) throw new IllegalArgumentException("Cart item not found.");
                }
                connection.commit();
            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public boolean removeItem(int userId, int cartItemId) throws Exception {
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM cart_items WHERE id=? AND user_id=?")) {
            statement.setInt(1, cartItemId);
            statement.setInt(2, userId);
            return statement.executeUpdate() == 1;
        }
    }

    public void clear(int userId) throws Exception {
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement("DELETE FROM cart_items WHERE user_id=?")) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        }
    }

    private void rollback(Connection connection, Exception exception) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            exception.addSuppressed(rollbackException);
        }
    }
}
