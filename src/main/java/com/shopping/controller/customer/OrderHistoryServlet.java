package com.shopping.controller.customer;

import com.shopping.model.User;
import com.shopping.service.OrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/orders")
public class OrderHistoryServlet extends HttpServlet {
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("customer");
        try {
            request.setAttribute("orders", orderService.getUserOrders(user.getId()));
            request.getRequestDispatcher("/customer/orders.jsp").forward(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }
}
