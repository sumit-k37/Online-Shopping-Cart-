package com.shopping.service;

import com.shopping.dao.ProductDAO;
import com.shopping.model.Product;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class ProductService {
    private final ProductDAO productDAO = new ProductDAO();
    public List<Product> getAvailableProducts() throws Exception { return productDAO.findAvailable(); }
    public List<Product> getAllProducts() throws Exception { return productDAO.findAll(); }
    public Product getProduct(int id) throws Exception { return productDAO.findById(id); }
    public boolean addProduct(Product product) throws Exception {
        validate(product);
        return productDAO.insert(product);
    }
    public boolean updateProduct(Product product) throws Exception {
        if (product == null || product.getId() <= 0) throw new IllegalArgumentException("Invalid product");
        validate(product);
        return productDAO.update(product);
    }
    public boolean deleteProduct(int id) throws Exception {
        if (id <= 0) throw new IllegalArgumentException("Invalid product");
        return productDAO.delete(id);
    }

    private void validate(Product product) {
        if (product == null || product.getName() == null || product.getName().isBlank()
                || product.getName().trim().length() > 160
                || product.getDescription() != null && product.getDescription().length() > 65535
                || product.getCategory() != null && product.getCategory().length() > 100
                || product.getImagePath() != null && product.getImagePath().length() > 500
                || product.getPrice() == null
                || product.getQuantity() < 0) {
            throw new IllegalArgumentException("Enter valid product details, a positive price, and non-negative stock.");
        }
        BigDecimal normalizedPrice;
        try {
            normalizedPrice = product.getPrice().setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Product price must have no more than two decimal places.", exception);
        }
        int integerDigits = normalizedPrice.precision() - normalizedPrice.scale();
        if (normalizedPrice.signum() <= 0 || normalizedPrice.precision() > 10 || integerDigits > 8) {
            throw new IllegalArgumentException("Product price is outside the supported range.");
        }
        product.setName(product.getName().trim());
        product.setPrice(normalizedPrice);
    }
}
