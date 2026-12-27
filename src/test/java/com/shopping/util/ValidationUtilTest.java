package com.shopping.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {
    @Test
    void validatesAndNormalizesRegistrationValues() {
        assertTrue(ValidationUtil.isValidEmail(" shopper@example.com "));
        assertEquals("shopper@example.com", ValidationUtil.normalizeEmail(" Shopper@Example.com "));
        assertTrue(ValidationUtil.isRegistrationPassword("Sufficient-42"));
        assertFalse(ValidationUtil.isRegistrationPassword("short"));
    }

    @Test
    void cardNumberValidationRejectsUnexpectedCharacters() {
        assertTrue(ValidationUtil.isValidCardNumber("4111 1111-1111 1111"));
        assertFalse(ValidationUtil.isValidCardNumber("4111x1111-1111 1111"));
    }
}
