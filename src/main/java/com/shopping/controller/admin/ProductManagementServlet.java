package com.shopping.controller.admin;

import com.shopping.model.Product;
import com.shopping.service.ProductService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

@MultipartConfig
@WebServlet("/admin/products")
public class ProductManagementServlet extends HttpServlet {
    private final ProductService productService = new ProductService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            String id = request.getParameter("id");
            if (id != null) {
                int productId = parseInteger(id, "Invalid product ID.");
                if (productId <= 0) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                    return;
                }
                Product product = productService.getProduct(productId);
                if (product == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("product", product);
                request.getRequestDispatcher("/admin/edit-product.jsp").forward(request, response);
                return;
            }
            showProducts(request, response);
        } catch (IllegalArgumentException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        try {
            if ("delete".equals(action)) {
                productService.deleteProduct(parseInteger(request.getParameter("id"), "Invalid product ID."));
            } else if ("add".equals(action) || "update".equals(action)) {
                Product product = new Product();
                product.setName(request.getParameter("name"));
                product.setDescription(request.getParameter("description"));
                product.setPrice(parsePrice(request.getParameter("price")));
                product.setCategory(request.getParameter("category"));
                product.setQuantity(parseInteger(request.getParameter("quantity"), "Enter a valid product quantity."));
                product.setImagePath(request.getParameter("imagePath"));

                if ("update".equals(action)) {
                    product.setId(parseInteger(request.getParameter("id"), "Invalid product ID."));
                    productService.updateProduct(product);
                } else {
                    productService.addProduct(product);
                }
            } else {
                throw new IllegalArgumentException("Invalid product action.");
            }
            response.sendRedirect(request.getContextPath() + "/admin/products");
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            request.setAttribute("error", exception.getMessage());
            try {
                showProducts(request, response);
            } catch (Exception loadException) {
                throw new ServletException(loadException);
            }
        } catch (Exception exception) {
            throw new ServletException(exception);
        }
    }

    private void showProducts(HttpServletRequest request, HttpServletResponse response) throws Exception, IOException, ServletException {
        request.setAttribute("products", productService.getAllProducts());
        request.getRequestDispatcher("/admin/products.jsp").forward(request, response);
    }

    private int parseInteger(String value, String message) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(message, exception);
        }
    }

    private BigDecimal parsePrice(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Enter a valid product price.");
        }
        try {
            return new BigDecimal(value).setScale(2, RoundingMode.UNNECESSARY);
        } catch (NumberFormatException | ArithmeticException exception) {
            throw new IllegalArgumentException("Enter a valid price with no more than two decimal places.", exception);
        }
    }
}
