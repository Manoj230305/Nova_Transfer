package com.example.moneytransfer.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class IdempotencyUtil {

    private IdempotencyUtil() {
        // Helper class
    }

    public static String createRequestHash(String sourceAccountId, String destinationAccountId, String amount, String currency) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String payload = sourceAccountId + ":" + destinationAccountId + ":" + amount + ":" + currency;
            byte[] hashBytes = digest.digest(payload.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte b : hashBytes) {
                builder.append(String.format("%02x", b));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Unable to compute idempotency hash", e);
        }
    }
}
