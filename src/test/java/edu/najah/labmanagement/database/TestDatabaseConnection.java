
package edu.najah.labmanagement.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class TestDatabaseConnection {

    private static final String EXPECTED_APPLICATION_URL =
            "jdbc:postgresql://localhost:5433/university_lab_management";

    private static final String TEST_DATABASE_URL =
            "jdbc:postgresql://localhost:5433/university_lab_management_test";

    public static Connection getConnection() throws SQLException {
        Properties properties = new Properties();

        try (InputStream input = TestDatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("database.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "database.properties was not found."
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new IllegalStateException(
                    "Failed to load database.properties.", e
            );
        }

        String applicationUrl = properties.getProperty("db.url");
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        if (!EXPECTED_APPLICATION_URL.equals(applicationUrl)) {
            throw new IllegalStateException(
                    "Unexpected application database URL. Test connection refused."
            );
        }

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Database credentials are missing."
            );
        }

        return DriverManager.getConnection(
                TEST_DATABASE_URL,
                username,
                password
        );
    }

    private TestDatabaseConnection() {
    }
}
