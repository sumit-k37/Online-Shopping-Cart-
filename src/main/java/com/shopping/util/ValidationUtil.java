package com.shopping.util;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.length() <= 190 && EMAIL.matcher(email.trim()).matches();
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isRegistrationPassword(String password) {
        if (password == null) return false;
        int byteLength = password.getBytes(StandardCharsets.UTF_8).length;
        return byteLength >= 8 && byteLength <= 72;
    }

    public static boolean isValidCardNumber(String cardNumber) {
        if (cardNumber == null) return false;
        String normalized = cardNumber.trim();
        if (!normalized.matches("[0-9 -]+")) return false;
        String digits = normalized.replaceAll("[ -]", "");
        if (digits.length() < 13 || digits.length() > 19) return false;

        int sum = 0;
        boolean doubleDigit = false;
        for (int i = digits.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(digits.charAt(i));
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) digit -= 9;
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return sum % 10 == 0;
    }

    public static boolean isPositiveInteger(String value) {
        if (value == null) return false;
        try { return new BigInteger(value).signum() > 0; }
        catch (NumberFormatException exception) { return false; }
    }
}
