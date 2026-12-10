package com.company.db;

import com.company.config.ConfigReader;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reusable JDBC helper (Day 5).
 * JDBC flow: load driver -> open Connection -> PreparedStatement -> execute -> read ResultSet -> close.
 * Uses embedded H2 (config db.url), so no database server install is needed for the demo.
 */
public final class DBUtils {
    private DBUtils() {}

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                ConfigReader.get("db.url"),
                ConfigReader.get("db.user"),
                ConfigReader.get("db.password", ""));
    }

    /** Creates the demo bookings table if it does not exist yet. Safe to call many times. */
    public static void initSchema() {
        String ddl = "CREATE TABLE IF NOT EXISTS bookings ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, "
                + "firstname VARCHAR(50), lastname VARCHAR(50), totalprice INT, "
                + "checkin VARCHAR(20), checkout VARCHAR(20))";
        try (Connection c = connect(); Statement st = c.createStatement()) {
            st.execute(ddl);
        } catch (SQLException e) {
            throw new RuntimeException("Cannot init bookings table", e);
        }
    }

    /** INSERT / UPDATE / DELETE. Returns the affected row count. */
    public static int executeUpdate(String sql, Object... params) {
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Update failed: " + sql, e);
        }
    }

    /** SELECT returning every row as a column-name -> value map. */
    public static List<Map<String, Object>> query(String sql, Object... params) {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= md.getColumnCount(); i++) {
                        row.put(md.getColumnLabel(i), rs.getObject(i));
                    }
                    rows.add(row);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Query failed: " + sql, e);
        }
        return rows;
    }

    public static Object querySingle(String sql, Object... params) {
        List<Map<String, Object>> rows = query(sql, params);
        if (rows.isEmpty()) {
            return null;
        }
        return rows.get(0).values().iterator().next();
    }

    /** Number of rows the SELECT returns. */
    public static int count(String sql, Object... params) {
        return query(sql, params).size();
    }

    public static int clearBookings() {
        return executeUpdate("DELETE FROM bookings");
    }

    public static int insertBooking(String firstname, String lastname, int totalprice) {
        return executeUpdate(
                "INSERT INTO bookings (firstname, lastname, totalprice, checkin, checkout) VALUES (?, ?, ?, ?, ?)",
                firstname, lastname, totalprice, "2026-02-01", "2026-02-05");
    }

    private static void bind(PreparedStatement ps, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
