package com.shopping.dao;

import com.shopping.model.CartItem;
import com.shopping.model.Order;
import com.shopping.model.OrderItem;
import com.shopping.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderDAO {
    public Order createOrder(int userId, String cardholderName, String cardLastFour) throws Exception {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                List<CartItem> items = new ArrayList<>();
                BigDecimal total = BigDecimal.ZERO;
                String cartSql = "SELECT c.product_id,c.quantity,p.name,p.price,p.quantity AS stock,p.active " +
                        "FROM cart_items c JOIN products p ON p.id=c.product_id " +
                        "WHERE c.user_id=? ORDER BY c.product_id FOR UPDATE";
                try (PreparedStatement statement = connection.prepareStatement(cartSql)) {
                    statement.setInt(1, userId);
                    try (ResultSet result = statement.executeQuery()) {
                        while (result.next()) {
                            int quantity = result.getInt("quantity");
                            if (!result.getBoolean("active")) {
                                throw new IllegalArgumentException("A product in your cart is no longer available.");
                            }
                            if (quantity < 1 || result.getInt("stock") < quantity) {
                                throw new IllegalArgumentException("A product in your cart no longer has enough stock.");
                            }
                            CartItem item = new CartItem();
                            item.setProductId(result.getInt("product_id"));
                            item.setProductName(result.getString("name"));
                            item.setQuantity(quantity);
                            item.setPrice(result.getBigDecimal("price"));
                            items.add(item);
                            total = total.add(item.getSubtotal());
                        }
                    }
                }
                if (items.isEmpty()) throw new IllegalArgumentException("Your cart is empty.");
                if (total.signum() <= 0) throw new IllegalArgumentException("Order total must be positive.");
                if (total.precision() > 12 || total.precision() - total.scale() > 10) {
                    throw new IllegalArgumentException("Order total exceeds the supported amount.");
                }

                Order order = new Order();
                try (PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO orders(user_id,total,status,payment_method,payment_status) " +
                                "VALUES(?,?,'PLACED','SIMULATED','PAID')", Statement.RETURN_GENERATED_KEYS)) {
                    statement.setInt(1, userId);
                    statement.setBigDecimal(2, total);
                    statement.executeUpdate();
                    try (ResultSet keys = statement.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("Order ID was not generated");
                        order.setId(keys.getInt(1));
                    }
                }

                try (PreparedStatement itemStatement = connection.prepareStatement(
                        "INSERT INTO order_items(order_id,product_id,product_name,quantity,unit_price) VALUES(?,?,?,?,?)");
                     PreparedStatement stockStatement = connection.prepareStatement(
                             "UPDATE products SET quantity=quantity-? WHERE id=? AND active=1 AND quantity>=?")) {
                    for (CartItem item : items) {
                        itemStatement.setInt(1, order.getId());
                        itemStatement.setInt(2, item.getProductId());
                        itemStatement.setString(3, item.getProductName());
                        itemStatement.setInt(4, item.getQuantity());
                        itemStatement.setBigDecimal(5, item.getPrice());
                        itemStatement.executeUpdate();

                        stockStatement.setInt(1, item.getQuantity());
                        stockStatement.setInt(2, item.getProductId());
                        stockStatement.setInt(3, item.getQuantity());
                        if (stockStatement.executeUpdate() != 1) {
                            throw new IllegalArgumentException("A product in your cart no longer has enough stock.");
                        }
                    }
                }

                String transactionReference = "TXN-" + UUID.randomUUID();
                try (PreparedStatement payment = connection.prepareStatement(
                        "INSERT INTO payments(order_id,payment_reference,card_last_four,cardholder_name,status) " +
                                "VALUES(?,?,?,?,'SIMULATED_SUCCESS')")) {
                    payment.setInt(1, order.getId());
                    payment.setString(2, transactionReference);
                    payment.setString(3, cardLastFour);
                    payment.setString(4, cardholderName);
                    payment.executeUpdate();
                }

                try (PreparedStatement statement = connection.prepareStatement("DELETE FROM cart_items WHERE user_id=?")) {
                    statement.setInt(1, userId);
                    statement.executeUpdate();
                }

                connection.commit();
                order.setUserId(userId);
                order.setTotalAmount(total);
                order.setStatus("PLACED");
                return order;
            } catch (Exception exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public List<Order> findAll() throws Exception {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*,u.full_name AS name,o.total AS total_amount FROM orders o " +
                "JOIN users u ON o.user_id=u.id ORDER BY o.created_at DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) orders.add(map(result));
        }
        return orders;
    }

    public List<Order> findByUser(int userId) throws Exception {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*,u.full_name AS name,o.total AS total_amount FROM orders o " +
                "JOIN users u ON o.user_id=u.id WHERE o.user_id=? ORDER BY o.created_at DESC";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) orders.add(map(result));
            }
        }
        return orders;
    }

    public Order findById(int orderId) throws Exception {
        String sql = "SELECT o.*,u.full_name AS name,o.total AS total_amount FROM orders o " +
                "JOIN users u ON o.user_id=u.id WHERE o.id=?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                Order order = map(result);
                try (PreparedStatement itemStatement = connection.prepareStatement(
                        "SELECT oi.* FROM order_items oi WHERE oi.order_id=?")) {
                    itemStatement.setInt(1, orderId);
                    try (ResultSet items = itemStatement.executeQuery()) {
                        while (items.next()) {
                            OrderItem item = new OrderItem();
                            item.setProductId(items.getInt("product_id"));
                            item.setProductName(items.getString("product_name"));
                            item.setQuantity(items.getInt("quantity"));
                            item.setUnitPrice(items.getBigDecimal("unit_price"));
                            order.getItems().add(item);
                        }
                    }
                }
                return order;
            }
        }
    }

    public String findStatus(int orderId) throws Exception {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT status FROM orders WHERE id=?")) {
            statement.setInt(1, orderId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("status") : null;
            }
        }
    }

    public boolean updateStatus(int orderId, String expectedStatus, String newStatus) throws Exception {
        String sql = "UPDATE orders SET status=? WHERE id=? AND status=?";
        try (Connection connection = DBConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, newStatus);
            statement.setInt(2, orderId);
            statement.setString(3, expectedStatus);
            return statement.executeUpdate() == 1;
        }
    }

    private Order map(ResultSet result) throws SQLException {
        Order order = new Order();
        order.setId(result.getInt("id"));
        order.setUserId(result.getInt("user_id"));
        order.setCustomerName(result.getString("name"));
        order.setTotalAmount(result.getBigDecimal("total_amount"));
        order.setStatus(result.getString("status"));
        order.setCreatedAt(result.getTimestamp("created_at"));
        return order;
    }

    private void rollback(Connection connection, Exception exception) {
        try {
            connection.rollback();
        } catch (SQLException rollbackException) {
            exception.addSuppressed(rollbackException);
        }
    }
}
