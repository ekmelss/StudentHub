package com.studenthub.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Paths;
import java.util.Properties;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Settings read from studenthub.properties (NFR-PC-05). */
class AppConfigTest {

    @AfterEach
    void resetSettings() {
        AppConfig.set(new Properties());
    }

    private static void use(String... pairs) {
        Properties p = new Properties();
        for (int i = 0; i < pairs.length; i += 2) p.setProperty(pairs[i], pairs[i + 1]);
        AppConfig.set(p);
    }

    @Test
    @DisplayName("Missing or blank settings use the default")
    void blankUsesDefault() {
        use("blank", "   ");
        assertEquals("def", AppConfig.get("missing", "def"));
        assertEquals("def", AppConfig.get("blank", "def"));
        assertEquals("", AppConfig.get("missing"));
    }

    @Test
    void valuesAreTrimmed() {
        use("db_host", "  localhost  ");
        assertEquals("localhost", AppConfig.get("db_host"));
    }

    @Test
    void readsBooleans() {
        use("a", "true", "b", "YES", "c", "1", "d", "no");
        assertTrue(AppConfig.getBool("a", false));
        assertTrue(AppConfig.getBool("b", false));
        assertTrue(AppConfig.getBool("c", false));
        assertFalse(AppConfig.getBool("d", true));
        assertTrue(AppConfig.getBool("missing", true));
    }

    @Test
    void readsNumbersWithFallback() {
        use("port", "3307", "bad", "abc", "rate", "0.04");
        assertEquals(3307, AppConfig.getInt("port", 3306));
        assertEquals(3306, AppConfig.getInt("bad", 3306));
        assertEquals(0.04, AppConfig.getDouble("rate", 0.05));
        assertEquals(0.05, AppConfig.getDouble("bad", 0.05));
    }

    @Test
    @DisplayName("Students register with a UiTM email by default (NFR-SE-09)")
    void studentDomain() {
        assertEquals("@student.uitm.edu.my", AppConfig.studentDomain());
        use("student_domain", "@Example.EDU");
        assertEquals("@example.edu", AppConfig.studentDomain());
    }

    @Test
    @DisplayName("Verification codes are hidden unless development mode is on")
    void showCodesIsOffByDefault() {
        assertFalse(AppConfig.showCodes());
        use("dev_show_codes", "true");
        assertTrue(AppConfig.showCodes());
    }

    @Test
    @DisplayName("Uploads are stored outside the project by default (NFR-SE-08)")
    void dataDirDefaultsToHomeFolder() {
        assertEquals(Paths.get(System.getProperty("user.home"), "StudentHub-mvc-data"), AppConfig.dataDir());
        use("data_dir", "D:/sh-data");
        assertEquals(Paths.get("D:/sh-data"), AppConfig.dataDir());
    }
}
