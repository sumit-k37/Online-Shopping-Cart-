package com.shopping.service;

import com.shopping.dao.CartDAO;
import com.shopping.model.CartItem;

import java.math.BigDecimal;
import java.util.List;

public class CartService {
    private final CartDAO cartDAO = new CartDAO();

    public void addToCart(int userId, int productId, int quantity) throws Exception {
        if (userId <= 0 || productId <= 0 || quantity < 1) throw new IllegalArgumentException("Invalid product or quantity.");
        cartDAO.addItem(userId, productId, quantity);
    }

    public List<CartItem> getCart(int userId) throws Exception { return cartDAO.findByUser(userId); }
    public void updateQuantity(int userId, int cartItemId, int quantity) throws Exception {
        if (userId <= 0 || cartItemId <= 0 || quantity < 1) throw new IllegalArgumentException("Quantity must be at least 1.");
        cartDAO.updateQuantity(userId, cartItemId, quantity);
    }
    public void removeItem(int userId, int cartItemId) throws Exception {
        if (userId <= 0 || cartItemId <= 0 || !cartDAO.removeItem(userId, cartItemId)) {
            throw new IllegalArgumentException("Cart item not found.");
        }
    }
    public void clearCart(int userId) throws Exception { cartDAO.clear(userId); }

    public BigDecimal getTotal(List<CartItem> items) {
        return items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
