package com.mysticalshop.auth_service.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public class TokenUtil {

    private TokenUtil() {
    }

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int BYTES_LENGTH = 32;
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final String ALGORITHM = "SHA-256";

    public static String toHex(byte[] bytes) {
        char[] chars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xff;
            chars[i * 2] = HEX[value >>> 4];
            chars[i * 2 + 1] = HEX[value & 0x0f];
        }
        return new String(chars);
    }

    public static String generateRefreshToken() {
        byte[] tokenBytes = new byte[BYTES_LENGTH];
        SECURE_RANDOM.nextBytes(tokenBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
    }

    public static String hashToken(String token) {
        try {
            byte[] hash =
                    MessageDigest.getInstance(ALGORITHM).digest(token.getBytes(StandardCharsets.UTF_8));
            return toHex(hash);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 недоступен", exception);
        }
    }
}
