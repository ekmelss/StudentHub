package com.studenthub.util;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Properties;

import com.studenthub.dao.DBConnection;
import com.studenthub.dao.UserDAO;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Runs once when Tomcat starts the app:
 *  1. reads WEB-INF/studenthub.properties,
 *  2. creates the database and its tables when they are missing (WEB-INF/sql/schema.sql),
 *  3. creates the first administrator account.
 * The database starts empty apart from that administrator: there is no sample data.
 */
@WebListener
public class AppListener implements ServletContextListener {
    private static volatile String problem;

    /** Why the app could not start, or null when it is fine. Shown on the login page. */
    public static String problem() { return problem; }

    @Override
    public void contextInitialized(ServletContextEvent e) {
        ServletContext ctx = e.getServletContext();
        ctx.setAttribute("cat", Catalog.all());
        try {
            Properties p = new Properties();
            try (InputStream in = ctx.getResourceAsStream("/WEB-INF/studenthub.properties")) {
                if (in != null) p.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            }
            AppConfig.set(p);
            DBConnection.configure(p);
            setupDatabase(ctx);
            createAdmin();
            problem = null;
            System.out.println("StudentHub: ready. Database " + DBConnection.describe() + ", uploads in " + AppConfig.dataDir() + ".");
        } catch (Exception x) {
            problem = "Cannot connect to MySQL (" + x.getMessage() + "). Check that the MySQL80 service is running"
                + " and the password in WEB-INF/studenthub.properties.";
            System.err.println("StudentHub: " + problem);
        }
    }

    private void setupDatabase(ServletContext ctx) throws Exception {
        String db = DBConnection.database();
        if (!db.matches("[A-Za-z0-9_]+")) throw new IllegalStateException("db_name may only use letters, digits and _");
        try (Connection c = DBConnection.getServerConnection(); Statement st = c.createStatement()) {
            st.execute("CREATE DATABASE IF NOT EXISTS `" + db + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
        try (Connection c = DBConnection.getConnection(); Statement st = c.createStatement()) {
            boolean has;
            try (ResultSet rs = st.executeQuery("SHOW TABLES LIKE 'verify_requests'")) { has = rs.next(); }
            if (!has) {
                String sql;
                try (InputStream in = ctx.getResourceAsStream("/WEB-INF/sql/schema.sql")) {
                    sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
                }
                for (String part : sql.split(";\\s*(\\r?\\n|$)")) if (!part.isBlank()) st.execute(part);
                System.out.println("StudentHub: tables created in " + db + ".");
            }
        }
    }

    private void createAdmin() {
        UserDAO users = new UserDAO();
        if (users.adminExists()) return;
        String email = AppConfig.get("admin_email", "admin@studenthub.local").toLowerCase();
        users.createAdmin(AppConfig.get("admin_name", "Administrator"), email, PasswordUtil.hash(AppConfig.get("admin_password", "Admin12345")));
        System.out.println("StudentHub: administrator account created: " + email);
    }
}
