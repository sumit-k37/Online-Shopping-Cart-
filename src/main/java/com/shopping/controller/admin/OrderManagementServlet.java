package com.shopping.controller.admin;

import com.shopping.service.OrderService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/orders")
public class OrderManagementServlet extends HttpServlet {
    private final OrderService orderService = new OrderService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            showOrders(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            orderService.updateStatus(orderId, request.getParameter("status"));
            response.sendRedirect(request.getContextPath() + "/admin/orders");
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", exception.getMessage());
            showOrders(request, response);
        } catch (IllegalStateException exception) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            request.setAttribute("error", exception.getMessage());
            showOrders(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }

    private void showOrders(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        try {
            request.setAttribute("orders", orderService.getAllOrders());
            request.getRequestDispatcher("/admin/orders.jsp").forward(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }
}
