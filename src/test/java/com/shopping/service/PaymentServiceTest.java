package com.shopping.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PaymentServiceTest {
    private final PaymentService paymentService = new PaymentService();

    @Test
    void rejectsExpiredCardsAndAcceptsValidSimulatedPaymentDetails() {
        assertFalse(paymentService.validate("4111111111111111", "01/20", "123", "Test Shopper"));
        assertTrue(paymentService.validate("4111111111111111", "12/99", "123", "Test Shopper"));
        assertEquals("1111", paymentService.getLastFour("4111 1111-1111 1111"));
    }
}
