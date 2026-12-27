package com.shopping.service;

import com.shopping.util.ValidationUtil;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class PaymentService {
    public boolean validate(String cardNumber, String expiry, String cvv, String cardholderName) {
        if (ValidationUtil.isBlank(cardNumber) || ValidationUtil.isBlank(expiry)
                || ValidationUtil.isBlank(cvv) || ValidationUtil.isBlank(cardholderName)) return false;
        if (!ValidationUtil.isValidCardNumber(cardNumber)) return false;
        if (!cvv.matches("^[0-9]{3,4}$") || cardholderName.trim().length() > 100
                || cardholderName.chars().anyMatch(Character::isISOControl)) return false;
        if (!expiry.matches("^(0[1-9]|1[0-2])/([0-9]{2})$")) return false;
        try {
            YearMonth expiration = YearMonth.parse(expiry, DateTimeFormatter.ofPattern("MM/yy"));
            return !expiration.isBefore(YearMonth.now());
        } catch (DateTimeParseException exception) {
            return false;
        }
    }

    public String getLastFour(String cardNumber) {
        String digits = cardNumber.replaceAll("[ -]", "");
        return digits.substring(digits.length() - 4);
    }
}
