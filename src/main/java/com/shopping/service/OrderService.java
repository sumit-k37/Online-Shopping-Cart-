package com.shopping.service;

import com.shopping.dao.OrderDAO;
import com.shopping.model.Order;

import java.util.Map;
import java.util.Set;
import java.util.List;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private static final Map<String, Set<String>> ORDER_TRANSITIONS = Map.of(
            "PLACED", Set.of("PROCESSING"),
            "PROCESSING", Set.of("SHIPPED"),
            "SHIPPED", Set.of("DELIVERED"));

    public Order placeOrder(int userId, String cardholderName, String cardLastFour) throws Exception {
        if (userId <= 0 || cardholderName == null || cardholderName.isBlank()
                || cardholderName.length() > 100 || cardLastFour == null || !cardLastFour.matches("[0-9]{4}")) {
            throw new IllegalArgumentException("Invalid payment details.");
        }
        return orderDAO.createOrder(userId, cardholderName.trim(), cardLastFour);
    }

    public List<Order> getAllOrders() throws Exception { return orderDAO.findAll(); }
    public List<Order> getUserOrders(int userId) throws Exception { return orderDAO.findByUser(userId); }
    public Order getOrder(int orderId) throws Exception { return orderDAO.findById(orderId); }

    public void updateStatus(int orderId, String newStatus) throws Exception {
        if (orderId <= 0 || newStatus == null) throw new IllegalArgumentException("Invalid order status request.");
        String currentStatus = orderDAO.findStatus(orderId);
        if (currentStatus == null) throw new IllegalArgumentException("Order not found.");
        if (!isAllowedTransition(currentStatus, newStatus)) {
            throw new IllegalArgumentException("That order status transition is not allowed.");
        }
        if (!orderDAO.updateStatus(orderId, currentStatus, newStatus)) {
            throw new IllegalStateException("Order status changed; reload the page and try again.");
        }
    }

    static boolean isAllowedTransition(String currentStatus, String newStatus) {
        return ORDER_TRANSITIONS.getOrDefault(currentStatus, Set.of()).contains(newStatus);
    }
}
