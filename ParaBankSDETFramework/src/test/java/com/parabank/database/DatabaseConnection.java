package com.parabank.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.parabank.config.ConfigReader;

public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    public static Connection getConnection()
            throws SQLException {

        if (!ConfigReader.isLocalEnvironment()) {

            throw new IllegalStateException(
                    "Database validation is supported "
                    + "only in the local environment.");
        }

        String url = ConfigReader.getProperty(
                "local.db.url");

        String username = ConfigReader.getProperty(
                "local.db.username");

        String password = System.getenv()
                .getOrDefault(
                    "PARABANK_DB_PASSWORD", "");

        if (url == null || url.isBlank()) {

            throw new IllegalStateException(
                    "Database URL is not configured.");
        }

        if (username == null || username.isBlank()) {

            throw new IllegalStateException(
                    "Database username is not configured.");
        }

        DriverManager.setLoginTimeout(10);

        Connection connection =
                DriverManager.getConnection(
                        url,
                        username,
                        password);

        try {

            connection.setReadOnly(true);

            return connection;

        } catch (SQLException e) {

            try {

                connection.close();

            } catch (SQLException closeException) {

                e.addSuppressed(closeException);
            }

            throw e;
        }
    }

    public static void verifyConnection()
            throws SQLException {

        try (Connection connection = getConnection()) {

            if (!connection.isValid(5)) {

                throw new SQLException(
                        "Database connection is invalid.");
            }

            System.out.println(
                    "[DATABASE] Connection successful");

            System.out.println(
                    "[DATABASE] Product: "
                    + connection.getMetaData()
                        .getDatabaseProductName());

            System.out.println(
                    "[DATABASE] Version: "
                    + connection.getMetaData()
                        .getDatabaseProductVersion());
        }
    }
}