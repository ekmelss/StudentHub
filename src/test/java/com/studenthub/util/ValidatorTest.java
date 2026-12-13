package com.studenthub.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

/** Input checks shared by the controllers (NFR-RE-06, NFR-LO-04). */
class ValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = {"012-345 6789", "0123456789", "011-2345 6789", "019 876 5432", " 0198765432 "})
    @DisplayName("Malaysian mobile numbers are accepted")
    void acceptsMalaysianMobile(String phone) {
        assertTrue(Validator.phone(phone));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"+60123456789", "0312345678", "12345", "012-345", "phone"})
    @DisplayName("Other phone formats are rejected")
    void rejectsOtherPhones(String phone) {
        assertFalse(Validator.phone(phone));
    }

    @ParameterizedTest
    @ValueSource(strings = {"2026123456@student.uitm.edu.my", "burgerbros.tapah@example.com", "a.b+c@mail.co"})
    void acceptsValidEmails(String email) {
        assertTrue(Validator.email(email));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"ali@", "@uitm.edu.my", "ali@@uitm.edu.my", "ali uitm.edu.my", "ali@localhost"})
    void rejectsInvalidEmails(String email) {
        assertFalse(Validator.email(email));
    }

    @Test
    @DisplayName("cut trims and shortens text to n characters")
    void cutTrimsAndShortens() {
        assertEquals("", Validator.cut(null, 5));
        assertEquals("hello", Validator.cut("  hello  ", 10));
        assertEquals("hel", Validator.cut("hello", 3));
    }

    @Test
    @DisplayName("cut never splits an emoji in half")
    void cutCountsCodePoints() {
        assertEquals("😀😀", Validator.cut("😀😀😀", 2));
    }

    @Test
    void toIntFallsBackToDefault() {
        assertEquals(42, Validator.toInt("42", 0));
        assertEquals(7, Validator.toInt(" 7 ", 0));
        assertEquals(-1, Validator.toInt("seven", -1));
        assertEquals(-1, Validator.toInt(null, -1));
    }

    @Test
    void toDoubleFallsBackToZero() {
        assertEquals(12.5, Validator.toDouble("12.50"));
        assertEquals(0, Validator.toDouble("abc"));
        assertEquals(0, Validator.toDouble(null));
    }

    @Test
    void checksDateAndTimeFormats() {
        assertTrue(Validator.date("2026-12-13"));
        assertFalse(Validator.date("13/12/2026"));
        assertFalse(Validator.date(null));
        assertTrue(Validator.time("09:30"));
        assertFalse(Validator.time("9:30"));
        assertFalse(Validator.time(null));
    }
}
