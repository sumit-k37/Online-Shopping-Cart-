package com.shopping.controller.admin;

import com.shopping.service.OrderService;
import com.shopping.service.ProductService;
import com.shopping.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setAttribute("products", new ProductService().getAllProducts());
            request.setAttribute("users", new UserService().getCustomers());
            request.setAttribute("orders", new OrderService().getAllOrders());
            request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }
}
