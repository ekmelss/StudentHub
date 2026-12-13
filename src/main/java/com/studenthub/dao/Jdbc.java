package com.studenthub.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Runs SQL with PreparedStatement for the DAO classes, so each DAO method is one statement plus a mapper.
 * Every value is sent as a parameter (?), never joined into the SQL text, so SQL injection is not possible.
 * Inside {@link #tx} all statements share one connection and are committed together.
 */
public final class Jdbc {
    private static final ThreadLocal<Connection> TX = new ThreadLocal<>();

    private Jdbc() {}

    /** Turns one result row into a JavaBean. */
    @FunctionalInterface
    public interface Mapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    /** Work done inside a transaction. */
    @FunctionalInterface
    public interface Work<T> {
        T run() throws SQLException;
    }

    /** A database error, unchecked so controllers can let it reach the error page. */
    public static final class DbException extends RuntimeException {
        private static final long serialVersionUID = 1L;
        DbException(SQLException e) { super(e.getMessage(), e); }
    }

    private static Connection open() throws SQLException {
        Connection c = TX.get();
        return c != null ? c : DBConnection.getConnection();
    }

    private static void close(Connection c) {
        if (c != null && TX.get() != c) {
            try { c.close(); } catch (SQLException ignored) {}
        }
    }

    private static void bind(PreparedStatement ps, Object... args) throws SQLException {
        for (int i = 0; i < args.length; i++) {
            Object a = args[i];
            if (a == null) ps.setNull(i + 1, Types.NULL);
            else if (a instanceof Boolean b) ps.setInt(i + 1, b ? 1 : 0);
            else ps.setObject(i + 1, a);
        }
    }

    public static <T> List<T> list(String sql, Mapper<T> m, Object... args) {
        Connection c = null;
        try {
            c = open();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, args);
                try (ResultSet rs = ps.executeQuery()) {
                    List<T> out = new ArrayList<>();
                    while (rs.next()) out.add(m.map(rs));
                    return out;
                }
            }
        } catch (SQLException e) {
            throw new DbException(e);
        } finally {
            close(c);
        }
    }

    public static <T> T one(String sql, Mapper<T> m, Object... args) {
        List<T> l = list(sql, m, args);
        return l.isEmpty() ? null : l.get(0);
    }

    /** INSERT, UPDATE or DELETE; returns the number of rows changed. */
    public static int update(String sql, Object... args) {
        Connection c = null;
        try {
            c = open();
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                bind(ps, args);
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DbException(e);
        } finally {
            close(c);
        }
    }

    /** INSERT; returns the new AUTO_INCREMENT id. */
    public static int insert(String sql, Object... args) {
        Connection c = null;
        try {
            c = open();
            try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                bind(ps, args);
                ps.executeUpdate();
                try (ResultSet k = ps.getGeneratedKeys()) { return k.next() ? k.getInt(1) : 0; }
            }
        } catch (SQLException e) {
            throw new DbException(e);
        } finally {
            close(c);
        }
    }

    /** The first column of the first row, or null. */
    public static Object scalar(String sql, Object... args) {
        return one(sql, rs -> rs.getObject(1), args);
    }

    public static int count(String sql, Object... args) {
        Object v = scalar(sql, args);
        return v == null ? 0 : ((Number) v).intValue();
    }

    public static double sum(String sql, Object... args) {
        Object v = scalar(sql, args);
        return v == null ? 0 : ((Number) v).doubleValue();
    }

    public static boolean exists(String sql, Object... args) { return scalar(sql, args) != null; }

    /** Runs the work in one transaction: everything is saved, or nothing. */
    public static <T> T tx(Work<T> w) {
        if (TX.get() != null) {
            try { return w.run(); } catch (SQLException e) { throw new DbException(e); }
        }
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            TX.set(c);
            try {
                T r = w.run();
                c.commit();
                return r;
            } catch (RuntimeException | SQLException e) {
                c.rollback();
                if (e instanceof SQLException se) throw new DbException(se);
                throw (RuntimeException) e;
            } finally {
                TX.remove();
            }
        } catch (SQLException e) {
            throw new DbException(e);
        }
    }

    /* ---------- reading columns ---------- */

    /** A DATETIME column as epoch milliseconds (0 when NULL). */
    public static long ms(ResultSet rs, String col) throws SQLException {
        Timestamp t = rs.getTimestamp(col);
        return t == null ? 0 : t.getTime();
    }

    public static double dbl(ResultSet rs, String col) throws SQLException {
        BigDecimal b = rs.getBigDecimal(col);
        return b == null ? 0 : b.doubleValue();
    }

    public static Double dblOrNull(ResultSet rs, String col) throws SQLException {
        BigDecimal b = rs.getBigDecimal(col);
        return b == null ? null : b.doubleValue();
    }

    public static Integer intOrNull(ResultSet rs, String col) throws SQLException {
        int v = rs.getInt(col);
        return rs.wasNull() ? null : v;
    }

    public static String str(ResultSet rs, String col) throws SQLException {
        String s = rs.getString(col);
        return s == null ? "" : s;
    }

    public static boolean hasColumn(ResultSet rs, String col) throws SQLException {
        var md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) if (md.getColumnLabel(i).equalsIgnoreCase(col)) return true;
        return false;
    }
}
