package com.shopping.controller.customer;

import com.shopping.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {
    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            request.setAttribute("products", productService.getAvailableProducts());
            request.getRequestDispatcher("/customer/products.jsp").forward(request, response);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }
}
