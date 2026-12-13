package com.studenthub.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens connections to MySQL with DriverManager.getConnection (as in Lecture 7).
 * Host, user and password come from WEB-INF/studenthub.properties.
 */
public final class DBConnection {
    private static String host = "localhost", port = "3306", db = "studenthub_mvc", user = "root", pass = "root";

    private DBConnection() {}

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL Connector/J is missing from WEB-INF/lib", e);
        }
    }

    /** Called once at startup by AppListener. */
    public static void configure(Properties p) {
        host = p.getProperty("db_host", host).trim();
        port = p.getProperty("db_port", port).trim();
        db = p.getProperty("db_name", db).trim();
        user = p.getProperty("db_user", user).trim();
        pass = p.getProperty("db_pass", pass).trim();
    }

    public static String database() { return db; }

    public static String describe() { return db + " on " + host + ":" + port; }

    private static String url(boolean withDb) {
        return "jdbc:mysql://" + host + ":" + port + "/" + (withDb ? db : "")
            + "?useUnicode=true&characterEncoding=UTF-8&useSSL=false&allowPublicKeyRetrieval=true"
            + "&connectionTimeZone=%2B08:00&forceConnectionTimeZoneToSession=true";
    }

    /** A connection to the StudentHub database. Close it after use (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(true), user, pass);
    }

    /** A connection to the MySQL server without a database (used to create it). */
    public static Connection getServerConnection() throws SQLException {
        return DriverManager.getConnection(url(false), user, pass);
    }
}
