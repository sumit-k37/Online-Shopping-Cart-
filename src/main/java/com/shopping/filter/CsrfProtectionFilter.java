package com.shopping.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

@WebFilter(urlPatterns = {"/login", "/register", "/logout", "/cart", "/payment", "/admin/*"})
public class CsrfProtectionFilter implements Filter {
    private static final String TOKEN_ATTRIBUTE = "csrfToken";
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        HttpServletResponse response = (HttpServletResponse) servletResponse;
        String method = request.getMethod();

        if ("GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method)) {
            HttpSession session = request.getSession();
            if (session.getAttribute(TOKEN_ATTRIBUTE) == null) {
                byte[] token = new byte[32];
                secureRandom.nextBytes(token);
                session.setAttribute(TOKEN_ATTRIBUTE, Base64.getUrlEncoder().withoutPadding().encodeToString(token));
            }
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(TOKEN_ATTRIBUTE);
        String supplied = request.getParameter("_csrf");
        if (expected == null || supplied == null || !MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.US_ASCII),
                supplied.getBytes(StandardCharsets.US_ASCII))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }
        chain.doFilter(request, response);
    }
}
