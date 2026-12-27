package com.shopping.controller.auth;

import com.shopping.model.User;
import com.shopping.service.UserService;
import com.shopping.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet(urlPatterns = {"/login", "/register", "/logout"})
public class AuthServlet extends HttpServlet {
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getServletPath();
        if ("/logout".equals(path)) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.getRequestDispatcher("/customer" + ("/register".equals(path) ? "/register.jsp" : "/login.jsp")).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String path = request.getServletPath();
        try {
            if ("/logout".equals(path)) {
                HttpSession session = request.getSession(false);
                if (session != null) session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
            } else if ("/register".equals(path)) {
                String name = request.getParameter("name");
                String email = request.getParameter("email");
                String password = request.getParameter("password");
                if (ValidationUtil.isBlank(name) || name.trim().length() > 120 || !ValidationUtil.isValidEmail(email)
                        || !ValidationUtil.isRegistrationPassword(password)) {
                    response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    request.setAttribute("error", "Enter a valid name and email, and a password of 8 to 72 UTF-8 bytes.");
                    request.getRequestDispatcher("/customer/register.jsp").forward(request, response);
                    return;
                }
                User user = new User();
                user.setName(name.trim());
                user.setEmail(ValidationUtil.normalizeEmail(email));
                user.setPassword(password);
                if (!userService.register(user)) {
                    request.setAttribute("error", "An account with this email already exists.");
                    response.setStatus(HttpServletResponse.SC_CONFLICT);
                    request.getRequestDispatcher("/customer/register.jsp").forward(request, response);
                    return;
                }
                request.setAttribute("success", "Registration successful. Please login.");
                request.getRequestDispatcher("/customer/login.jsp").forward(request, response);
            } else {
                User user = userService.login(request.getParameter("email"), request.getParameter("password"));
                if (user == null) {
                    request.setAttribute("error", "Invalid email or password.");
                    request.getRequestDispatcher("/customer/login.jsp").forward(request, response);
                    return;
                }
                HttpSession session = request.getSession();
                session.removeAttribute("admin");
                request.changeSessionId();
                session.setAttribute("customer", user);
                response.sendRedirect(request.getContextPath() + "/products");
            }
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }
}
