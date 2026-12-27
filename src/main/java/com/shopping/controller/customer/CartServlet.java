package com.shopping.controller.customer;

import com.shopping.model.User;
import com.shopping.service.CartService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("customer");
        try {
            var items = cartService.getCart(user.getId());
            request.setAttribute("cartItems", items);
            request.setAttribute("total", cartService.getTotal(items));
            request.getRequestDispatcher("/customer/cart.jsp").forward(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("customer");
        String action = request.getParameter("action");
        try {
            if ("add".equals(action)) {
                cartService.addToCart(user.getId(), parseInteger(request.getParameter("productId")), parseInteger(request.getParameter("quantity")));
            } else if ("update".equals(action)) {
                cartService.updateQuantity(user.getId(), parseInteger(request.getParameter("cartItemId")), parseInteger(request.getParameter("quantity")));
            } else if ("remove".equals(action)) {
                cartService.removeItem(user.getId(), parseInteger(request.getParameter("cartItemId")));
            } else {
                throw new IllegalArgumentException("Invalid cart action.");
            }
            response.sendRedirect(request.getContextPath() + "/cart");
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", exception.getMessage());
            doGet(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }

    private int parseInteger(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Enter a valid quantity and cart item.", exception);
        }
    }
}
