package com.demo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    // Defaults match the supplied reference project, except for the database name.
    // Edit these values for your MySQL installation, or set the environment variables.
    private static final String URL = setting("HOTEL_DB_URL", "jdbc:mysql://localhost:3306/hotel_db");
    private static final String USER = setting("HOTEL_DB_USER", "root");
    private static final String PASSWORD = setting("HOTEL_DB_PASSWORD", "Pavan@123");

    private DBConnection() {
    }

    private static String setting(String key, String fallback) {
        String value = System.getenv(key);
        return value == null ? fallback : value;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
