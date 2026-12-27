package com.shopping.util;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.regex.Pattern;

public class PasswordUtil {
    private static final Pattern LEGACY_SHA256 = Pattern.compile("^[0-9a-fA-F]{64}$");
    private static final int BCRYPT_COST = 12;

    public static String hash(String password) {
        if (password == null) throw new IllegalArgumentException("Password is required");
        return BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_COST));
    }

    public static boolean verify(String password, String encodedPassword) {
        if (password == null || encodedPassword == null) return false;
        if (encodedPassword.startsWith("$2a$")) {
            try {
                return BCrypt.checkpw(password, encodedPassword);
            } catch (IllegalArgumentException exception) {
                return false;
            }
        }
        if (!LEGACY_SHA256.matcher(encodedPassword).matches()) return false;
        return MessageDigest.isEqual(
                legacySha256(password).getBytes(StandardCharsets.US_ASCII),
                encodedPassword.toLowerCase(Locale.ROOT).getBytes(StandardCharsets.US_ASCII));
    }

    public static boolean needsRehash(String encodedPassword) {
        return encodedPassword != null && LEGACY_SHA256.matcher(encodedPassword).matches();
    }

    public static boolean canHashWithBCrypt(String password) {
        return password != null && password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }

    private static String legacySha256(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder value = new StringBuilder();
            for (byte valueByte : bytes) value.append(String.format("%02x", valueByte & 0xff));
            return value.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
