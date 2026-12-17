// Yu Yilu (S1580508) - BIT235 Assessment 2 Part B
package com.bit235.wiki;

import com.bit235.wiki.util.PasswordHasher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for the password hashing helper.
 */
class PasswordHasherTest {

    @Test
    void hashDoesNotStoreThePlainTextPassword() {
        String plain = "1";
        String hash = PasswordHasher.hash(plain);

        assertNotEquals(plain, hash, "the hash must not equal the plain password");
        assertEquals(64, hash.length(), "SHA-256 hex hash has 64 characters");
    }

    @Test
    void samePasswordAlwaysProducesTheSameHash() {
        assertEquals(PasswordHasher.hash("admin123"), PasswordHasher.hash("admin123"));
    }

    @Test
    void differentPasswordsProduceDifferentHashes() {
        assertNotEquals(PasswordHasher.hash("admin123"), PasswordHasher.hash("admin124"));
    }

    @Test
    void matchesReturnsTrueForCorrectPasswordAndFalseForWrongPassword() {
        String storedHash = PasswordHasher.hash("1");

        assertTrue(PasswordHasher.matches("1", storedHash));
        assertFalse(PasswordHasher.matches("2", storedHash));
        assertFalse(PasswordHasher.matches("", storedHash));
        assertFalse(PasswordHasher.matches(null, storedHash));
    }

    @Test
    void hashRejectsNullPassword() {
        assertThrows(IllegalArgumentException.class, () -> PasswordHasher.hash(null));
    }
}
