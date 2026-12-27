package com.shopping.util;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class DBConnection {
    public static Connection getConnection() throws Exception {
        Properties properties = new Properties();
        try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) throw new IllegalStateException("db.properties was not found");
            properties.load(input);
        }

        String url = environmentOrProperty("DB_URL", "db.url", properties);
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (url == null || url.isBlank()) {
            throw new IllegalStateException("Set DB_URL or configure db.url in db.properties");
        }
        if (user == null || user.isBlank()) {
            throw new IllegalStateException("Set the DB_USER environment variable");
        }
        if (password == null) {
            throw new IllegalStateException("Set the DB_PASSWORD environment variable");
        }

        Class.forName("com.mysql.cj.jdbc.Driver");
        return DriverManager.getConnection(url, user, password);
    }

    private static String environmentOrProperty(String environmentName, String propertyName, Properties properties) {
        String value = System.getenv(environmentName);
        return value == null || value.isBlank() ? properties.getProperty(propertyName) : value;
    }
}
