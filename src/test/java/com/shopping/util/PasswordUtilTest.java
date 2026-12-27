package com.shopping.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilTest {
    @Test
    void hashesAndVerifiesPasswordsWithBCrypt() {
        String password = "Test-password-42";
        String encoded = PasswordUtil.hash(password);

        assertTrue(encoded.startsWith("$2a$12$"));
        assertTrue(PasswordUtil.verify(password, encoded));
        assertFalse(PasswordUtil.verify("not-the-password", encoded));
        assertFalse(PasswordUtil.needsRehash(encoded));
    }

    @Test
    void verifiesLegacySha256AndMarksItForUpgrade() {
        String legacyHash = "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9";

        assertTrue(PasswordUtil.verify("admin123", legacyHash));
        assertFalse(PasswordUtil.verify("wrong-password", legacyHash));
        assertTrue(PasswordUtil.needsRehash(legacyHash));
    }

    @Test
    void doesNotAllowBCryptInputsBeyondItsByteLimit() {
        assertFalse(PasswordUtil.canHashWithBCrypt("é".repeat(37)));
        assertTrue(PasswordUtil.canHashWithBCrypt("é".repeat(36)));
    }
}
