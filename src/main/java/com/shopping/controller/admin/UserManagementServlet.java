package com.shopping.controller.admin;

import com.shopping.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/admin/users")
public class UserManagementServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setAttribute("users", new UserService().getCustomers());
            request.getRequestDispatcher("/admin/users.jsp").forward(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }
}
