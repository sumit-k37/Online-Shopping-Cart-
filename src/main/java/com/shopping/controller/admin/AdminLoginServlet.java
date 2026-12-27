package com.shopping.controller.admin;

import com.shopping.model.User;
import com.shopping.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet(urlPatterns = {"/admin/login", "/admin/logout"})
public class AdminLoginServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if ("/admin/logout".equals(request.getServletPath())) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }
        request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            if ("/admin/logout".equals(request.getServletPath())) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    session.removeAttribute("admin");
                    request.changeSessionId();
                }
                response.sendRedirect(request.getContextPath() + "/admin/login");
                return;
            }
            User user = userService.login(request.getParameter("email"), request.getParameter("password"));
            if (user == null || !"ADMIN".equals(user.getRole())) {
                request.setAttribute("error", "Invalid administrator credentials.");
                request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
                return;
            }
            HttpSession session = request.getSession();
            session.removeAttribute("customer");
            request.changeSessionId();
            session.setAttribute("admin", user);
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }
}
