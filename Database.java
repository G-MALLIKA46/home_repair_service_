package com.homerepair;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * All communication with MySQL goes through this class.
 * The "?" marks in SQL are filled in safely by PreparedStatement,
 * which protects against SQL injection.
 */
public class Database {

    /** Opens a connection using the settings in db.properties. */
    public static Connection connect() throws SQLException {
        Properties p = new Properties();
        try (InputStream in = new FileInputStream("db.properties")) {
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("db.properties not found. Copy db.properties.example to db.properties.");
        }
        return DriverManager.getConnection(
                p.getProperty("db.url"), p.getProperty("db.user"), p.getProperty("db.password"));
    }

    /** For INSERT, UPDATE and DELETE. Returns the number of rows changed. */
    public static int update(String sql, Object... values) throws SQLException {
        try (Connection con = connect(); PreparedStatement ps = prepare(con, sql, values)) {
            return ps.executeUpdate();
        }
    }

    /** For SELECT. Returns every row as an array of column values. */
    public static List<Object[]> query(String sql, Object... values) throws SQLException {
        try (Connection con = connect();
             PreparedStatement ps = prepare(con, sql, values);
             ResultSet rs = ps.executeQuery()) {
            int columns = rs.getMetaData().getColumnCount();
            List<Object[]> rows = new ArrayList<>();
            while (rs.next()) {
                Object[] row = new Object[columns];
                for (int i = 0; i < columns; i++) {
                    row[i] = rs.getString(i + 1);
                }
                rows.add(row);
            }
            return rows;
        }
    }

    private static PreparedStatement prepare(Connection con, String sql, Object[] values) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < values.length; i++) {
            ps.setObject(i + 1, values[i]);
        }
        return ps;
    }
}
