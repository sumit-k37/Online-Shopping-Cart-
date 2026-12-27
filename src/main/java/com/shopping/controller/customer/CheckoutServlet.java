package com.shopping.controller.customer;

import com.shopping.model.User;
import com.shopping.service.CartService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private final CartService cartService = new CartService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("customer");
        try {
            var items = cartService.getCart(user.getId());
            if (items.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/cart");
                return;
            }
            request.setAttribute("cartItems", items);
            request.setAttribute("total", cartService.getTotal(items));
            request.getRequestDispatcher("/customer/checkout.jsp").forward(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }
}
