package com.studenthub.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.ZonedDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Formatting used by the pages (NFR-LO-02, NFR-LO-03). */
class FmtTest {

    /** 13 Dec 2026, 2:30 PM in Malaysia. */
    private static final long AFTERNOON = ZonedDateTime.of(2026, 12, 13, 14, 30, 0, 0, Fmt.TZ).toInstant().toEpochMilli();

    @Test
    @DisplayName("Amounts are shown in Ringgit with two decimal places")
    void formatsRinggit() {
        assertEquals("RM 12.50", Fmt.rm(12.5));
        assertEquals("RM 1,234.50", Fmt.rm(1234.5));
        assertEquals("RM 0.00", Fmt.rm(0));
        assertEquals("3.00", Fmt.money2(3));
    }

    @Test
    @DisplayName("Dates and times use Malaysia time")
    void formatsMalaysiaDateAndTime() {
        assertEquals("13 Dec 2026", Fmt.fDY(AFTERNOON));
        assertEquals("13 Dec", Fmt.fD(AFTERNOON));
        assertEquals("2:30 pm", Fmt.fT(AFTERNOON));
        assertEquals("2026-12-13", Fmt.ymd(AFTERNOON));
    }

    @Test
    void emptyTimeGivesEmptyText() {
        assertEquals("", Fmt.fDY(0));
        assertEquals("", Fmt.fD(0));
        assertEquals("", Fmt.fT(0));
    }

    @ParameterizedTest
    @CsvSource({"Completed,ok", "Approved,ok", "Cancelled,bad", "Refund Due,bad", "Draft,n", "Placed,''"})
    void choosesStatusChipColour(String status, String css) {
        assertEquals(css, Fmt.chipClass(status));
    }

    @Test
    void chipClassOfNullIsEmpty() {
        assertEquals("", Fmt.chipClass(null));
    }

    @ParameterizedTest
    @CsvSource({"Nur Aisyah binti Ahmad,NA", "Ahmad bin Ali,AA", "Tan Ah Seng,TA", "ali,A"})
    @DisplayName("Initials skip bin and binti")
    void makesInitials(String name, String initials) {
        assertEquals(initials, Fmt.initials(name));
    }

    @Test
    void initialsOfBlankNameIsQuestionMark() {
        assertEquals("?", Fmt.initials(null));
        assertEquals("?", Fmt.initials("   "));
    }

    @Test
    @DisplayName("Order codes go both ways: 1 <-> SH-10001")
    void orderCodeRoundTrip() {
        assertEquals("SH-10001", Fmt.orderCode(1));
        assertEquals(1, Fmt.orderIdFrom("SH-10001"));
        assertEquals(1, Fmt.orderIdFrom("sh 10001"));
        assertEquals(0, Fmt.orderIdFrom(null));
        assertEquals(0, Fmt.orderIdFrom("no digits"));
        assertEquals(0, Fmt.orderIdFrom("SH-5"));
        assertEquals(0, Fmt.orderIdFrom("1234567890"));
    }

    @Test
    void formatsCommissionRates() {
        assertEquals("5", Fmt.pct(0.05));
        assertEquals("3", Fmt.pct(0.03));
        assertEquals("2.5", Fmt.pct(0.025));
    }

    @Test
    @DisplayName("Phone numbers become call and WhatsApp links")
    void makesPhoneLinks() {
        assertEquals("0123456789", Fmt.tel("012-345 6789"));
        assertEquals("60123456789", Fmt.wa("012-345 6789"));
        assertEquals("", Fmt.tel(null));
    }

    @Test
    void sharesAreRelativeToTheLargestValue() {
        assertEquals(50.0, Fmt.share(5, 10));
        assertEquals(33.3, Fmt.share(1, 3));
        assertEquals(0, Fmt.share(1, 0));
    }

    @Test
    void artFallsBackToDefaultColours() {
        assertEquals(3, Fmt.art(null).size());
        assertEquals(Fmt.art(null), Fmt.art("#111,#222"));
        assertEquals(List.of("#111", "#222", "#333"), Fmt.art("#111,#222,#333"));
    }

    @Test
    void repeatAndHas() {
        assertEquals("***", Fmt.repeat("*", 3));
        assertEquals("", Fmt.repeat("*", 0));
        assertTrue(Fmt.has(List.of("a", "b"), "a"));
        assertFalse(Fmt.has(null, "a"));
    }

    @Test
    @DisplayName("The vendor has 5 minutes to accept a paid order (NFR-RE-03)")
    void countdownStartsAtFiveMinutes() {
        String justPaid = Fmt.countdown(Fmt.now());
        assertTrue(justPaid.equals("5:00") || justPaid.equals("4:59"), justPaid);
        assertEquals("0:00", Fmt.countdown(Fmt.now() - 600_000));
    }
}
