// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Small helper that turns a plain-text password into a SHA-256 hash.
 *
 * Why hashing? If someone reads the admin data, they should not be able to see
 * the real passwords. A hash is one-way: the same password always gives the same
 * hash, so login can compare hashes without ever storing the plain text.
 * A fixed salt is added before hashing so simple pre-computed hash tables
 * cannot be used directly.
 */
public final class PasswordHasher {

    private static final String SALT = "bit235-wiki-salt:";

    private PasswordHasher() {
        // utility class - no objects needed
    }

    /**
     * Returns the SHA-256 hash of the password as a 64-character hexadecimal string.
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password cannot be null");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashedBytes = digest.digest((SALT + plainPassword).getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hashedBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is always available in every Java runtime
            throw new IllegalStateException("SHA-256 algorithm is not available", e);
        }
    }

    /**
     * Checks a submitted plain-text password against a stored hash.
     */
    public static boolean matches(String plainPassword, String storedHash) {
        if (plainPassword == null || storedHash == null) {
            return false;
        }
        return hash(plainPassword).equals(storedHash);
    }
}
