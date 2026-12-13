package com.studenthub.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Password hashing and random codes (NFR-SE-01, NFR-SE-02, NFR-SE-04). */
class PasswordUtilTest {

    @Test
    @DisplayName("Passwords are stored as bcrypt hashes with cost factor 10")
    void hashUsesBcryptCost10() {
        String h = PasswordUtil.hash("Secret123");
        assertTrue(h.startsWith("$2a$10$"), h);
        assertFalse(h.contains("Secret123"));
    }

    @Test
    @DisplayName("The same password gives a different hash each time (random salt)")
    void hashIsSalted() {
        assertNotEquals(PasswordUtil.hash("Secret123"), PasswordUtil.hash("Secret123"));
    }

    @Test
    void verifyAcceptsOnlyTheRightPassword() {
        String h = PasswordUtil.hash("Secret123");
        assertTrue(PasswordUtil.verify("Secret123", h));
        assertFalse(PasswordUtil.verify("secret123", h));
        assertFalse(PasswordUtil.verify("", h));
    }

    @Test
    @DisplayName("Hashes made by PHP ($2y$) are also accepted")
    void verifyAcceptsPhpPrefix() {
        String h = PasswordUtil.hash("Secret123");
        assertTrue(PasswordUtil.verify("Secret123", "$2y$" + h.substring(4)));
    }

    @Test
    void verifyRejectsMissingOrBrokenHashes() {
        assertFalse(PasswordUtil.verify(null, PasswordUtil.hash("Secret123")));
        assertFalse(PasswordUtil.verify("Secret123", null));
        assertFalse(PasswordUtil.verify("Secret123", "short"));
        assertFalse(PasswordUtil.verify("Secret123", "this-is-not-a-bcrypt-hash-at-all"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"abcdefg1", "Password1", "1234567a", "pass word 2"})
    @DisplayName("A strong password has 8+ characters with a letter and a number")
    void acceptsStrongPasswords(String pw) {
        assertTrue(PasswordUtil.strong(pw));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"abc1", "abcdefgh", "12345678", "Pass12"})
    void rejectsWeakPasswords(String pw) {
        assertFalse(PasswordUtil.strong(pw));
    }

    @Test
    @DisplayName("randInt stays inside its range, e.g. 4-digit delivery codes")
    void randIntStaysInRange() {
        for (int i = 0; i < 2000; i++) {
            int n = PasswordUtil.randInt(1000, 9999);
            assertTrue(n >= 1000 && n <= 9999, String.valueOf(n));
        }
    }

    @Test
    void randHexHasTwoCharactersPerByte() {
        String a = PasswordUtil.randHex(16);
        assertEquals(32, a.length());
        assertTrue(a.matches("[0-9a-f]+"));
        assertNotEquals(a, PasswordUtil.randHex(16));
    }

    @Test
    void sha256MatchesTheStandardTestVector() {
        assertEquals("ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", PasswordUtil.sha256("abc"));
    }

    @Test
    void sameComparesCodes() {
        assertTrue(PasswordUtil.same("123456", "123456"));
        assertFalse(PasswordUtil.same("123456", "123457"));
        assertFalse(PasswordUtil.same(null, "123456"));
        assertFalse(PasswordUtil.same("123456", null));
    }
}
