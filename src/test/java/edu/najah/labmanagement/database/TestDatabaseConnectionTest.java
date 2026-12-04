
package edu.najah.labmanagement.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TestDatabaseConnectionTest {

    @Test
    void shouldConnectToTestDatabase() throws SQLException {
        try (Connection connection = TestDatabaseConnection.getConnection()) {

            assertNotNull(connection);
            assertEquals(false, connection.isClosed());

            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT current_database()"
            );
                 ResultSet result = statement.executeQuery()) {

                result.next();

                assertEquals(
                        "university_lab_management_test",
                        result.getString(1)
                );
            }
        }
    }
}
