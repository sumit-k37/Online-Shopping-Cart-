package com.shopping.controller.customer;

import com.shopping.model.User;
import com.shopping.service.OrderService;
import com.shopping.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/payment")
public class PaymentServlet extends HttpServlet {
    private final PaymentService paymentService = new PaymentService();
    private final OrderService orderService = new OrderService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("customer");
        String cardNumber = request.getParameter("cardNumber");
        String expiry = request.getParameter("expiry");
        String cvv = request.getParameter("cvv");
        String cardholderName = request.getParameter("cardholderName");

        if (!paymentService.validate(cardNumber, expiry, cvv, cardholderName)) {
            request.setAttribute("error", "Invalid card details. For testing, use card number 4111111111111111.");
            request.getRequestDispatcher("/customer/payment.jsp").forward(request, response);
            return;
        }

        try {
            var order = orderService.placeOrder(user.getId(), cardholderName.trim(), paymentService.getLastFour(cardNumber));
            request.setAttribute("order", orderService.getOrder(order.getId()));
            request.getRequestDispatcher("/customer/order-confirmation.jsp").forward(request, response);
        } catch (IllegalArgumentException exception) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            request.setAttribute("error", exception.getMessage());
            request.getRequestDispatcher("/customer/payment.jsp").forward(request, response);
        } catch (Exception exception) {
            getServletContext().log("Payment processing failed", exception);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("error", "Payment could not be completed. Please try again or contact support.");
            request.getRequestDispatcher("/customer/payment.jsp").forward(request, response);
        }
    }
}
