package com.homerepair;

import java.sql.SQLException;
import java.util.List;

/** Database work for the users table. */
public class UserDao {

    public static void createDefaultAdminIfNone() throws SQLException {
        if (Database.query("SELECT user_id FROM users LIMIT 1").isEmpty()) {
            add("admin", "admin123", "ADMIN");
        }
    }

    public static void add(String username, String password, String role) throws SQLException {
        Database.update("INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)",
                username, PasswordUtil.hash(password), role);
    }

    /** Returns the user's role if the login is correct, otherwise null. */
    public static String login(String username, String password) throws SQLException {
        List<Object[]> rows = Database.query(
                "SELECT password_hash, role FROM users WHERE username = ?", username);
        if (rows.isEmpty() || !PasswordUtil.matches(password, (String) rows.get(0)[0])) {
            return null;
        }
        return (String) rows.get(0)[1];
    }

    public static void changePassword(String username, String newPassword) throws SQLException {
        Database.update("UPDATE users SET password_hash = ? WHERE username = ?",
                PasswordUtil.hash(newPassword), username);
    }
}
