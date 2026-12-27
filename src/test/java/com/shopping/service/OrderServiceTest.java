package com.shopping.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {
    @Test
    void allowsOnlyForwardFulfillmentTransitions() {
        assertTrue(OrderService.isAllowedTransition("PLACED", "PROCESSING"));
        assertTrue(OrderService.isAllowedTransition("PROCESSING", "SHIPPED"));
        assertTrue(OrderService.isAllowedTransition("SHIPPED", "DELIVERED"));
        assertFalse(OrderService.isAllowedTransition("PLACED", "SHIPPED"));
        assertFalse(OrderService.isAllowedTransition("DELIVERED", "CANCELLED"));
    }
}
