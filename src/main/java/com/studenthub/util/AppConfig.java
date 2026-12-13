package com.studenthub.util;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Settings from WEB-INF/studenthub.properties, loaded once by AppListener. */
public final class AppConfig {
    private static Properties p = new Properties();

    private AppConfig() {}

    static void set(Properties props) { p = props; }

    public static String get(String key) { return get(key, ""); }

    public static String get(String key, String def) {
        String v = p.getProperty(key);
        return v == null || v.isBlank() ? def : v.trim();
    }

    public static boolean getBool(String key, boolean def) {
        String v = get(key, "");
        return v.isEmpty() ? def : v.equalsIgnoreCase("true") || v.equals("1") || v.equalsIgnoreCase("yes");
    }

    public static int getInt(String key, int def) {
        try { return Integer.parseInt(get(key, String.valueOf(def))); } catch (NumberFormatException e) { return def; }
    }

    public static double getDouble(String key, double def) {
        try { return Double.parseDouble(get(key, String.valueOf(def))); } catch (NumberFormatException e) { return def; }
    }

    public static String studentDomain() { return get("student_domain", "@student.uitm.edu.my").toLowerCase(); }

    public static boolean showCodes() { return getBool("dev_show_codes", false); }

    /** Folder for uploads, outside the project so an Eclipse Clean does not delete them. */
    public static Path dataDir() {
        String d = get("data_dir", Paths.get(System.getProperty("user.home"), "StudentHub-mvc-data").toString());
        return Paths.get(d);
    }
}
