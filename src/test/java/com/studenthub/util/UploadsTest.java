package com.studenthub.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Uploads are checked by their content, not by the file name (NFR-SE-08). */
class UploadsTest {

    private static byte[] bytes(int... b) {
        byte[] out = new byte[b.length];
        for (int i = 0; i < b.length; i++) out[i] = (byte) b[i];
        return out;
    }

    @Test
    void recognisesJpeg() {
        assertEquals("image/jpeg", Uploads.sniff(bytes(0xFF, 0xD8, 0xFF, 0xE0, 0, 0x10)));
    }

    @Test
    void recognisesPng() {
        assertEquals("image/png", Uploads.sniff(bytes(0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0)));
    }

    @Test
    void recognisesPdf() {
        assertEquals("application/pdf", Uploads.sniff("%PDF-1.7\n".getBytes(StandardCharsets.US_ASCII)));
    }

    @Test
    @DisplayName("A text or script file renamed to .jpg is rejected")
    void rejectsDisguisedFiles() {
        assertNull(Uploads.sniff("<script>alert(1)</script>".getBytes(StandardCharsets.US_ASCII)));
        assertNull(Uploads.sniff("GIF89a......".getBytes(StandardCharsets.US_ASCII)));
        assertNull(Uploads.sniff(bytes(0x4D, 0x5A, 0x90, 0x00, 0x03)));
    }

    @Test
    void rejectsFilesTooShortToCheck() {
        assertNull(Uploads.sniff(new byte[0]));
        assertNull(Uploads.sniff(bytes(0xFF, 0xD8, 0xFF)));
    }

    @Test
    @DisplayName("The file size limit is 5 MB (NFR-PS-06)")
    void maxIsFiveMegabytes() {
        assertEquals(5L * 1024 * 1024, Uploads.MAX);
    }
}
