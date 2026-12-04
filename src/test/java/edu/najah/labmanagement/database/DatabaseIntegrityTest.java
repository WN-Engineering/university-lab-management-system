
package edu.najah.labmanagement.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DatabaseIntegrityTest {

    private Connection connection;

    @BeforeEach
    void setUp() throws SQLException {
        connection = TestDatabaseConnection.getConnection();
        connection.setAutoCommit(false);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            connection.rollback();
            connection.close();
        }
    }

    @Test
    void shouldRejectSessionWithInvalidTimeRange() throws SQLException {
        int labId = insertLaboratory();
        int instructorId = insertInstructor();

        assertSqlState(
                "INSERT INTO lab_session "
                + "(lab_id, instructor_id, session_date, start_time, end_time) "
                + "VALUES (?, ?, CURRENT_DATE, '12:00', '11:00')",
                "23514",
                labId,
                instructorId
        );
    }

    @Test
    void shouldRejectNonPositiveRequiredQuantity() throws SQLException {
        int labId = insertLaboratory();
        int itemId = insertItem();

        assertSqlState(
                "INSERT INTO table_requirement "
                + "(lab_id, item_id, required_quantity) "
                + "VALUES (?, ?, 0)",
                "23514",
                labId,
                itemId
        );
    }

    @Test
    void shouldRejectSecondAdmin() throws SQLException {
        insertAdmin("admin1");

        assertSqlState(
                "INSERT INTO app_user (username, password_hash, role) "
                + "VALUES (?, ?, 'ADMIN')",
                "23505",
                "admin2",
                "test_hash"
        );
    }

    private int insertLaboratory() throws SQLException {
        return insertAndReturnId(
                "INSERT INTO laboratory (name, room_number) "
                + "VALUES ('Test Lab', '101') RETURNING lab_id"
        );
    }

    private int insertInstructor() throws SQLException {
        return insertAndReturnId(
                "INSERT INTO instructor (name) "
                + "VALUES ('Test Instructor') RETURNING instructor_id"
        );
    }

    private int insertItem() throws SQLException {
        return insertAndReturnId(
                "INSERT INTO item (name, unit) "
                + "VALUES ('Test Item', 'piece') RETURNING item_id"
        );
    }

    private int insertAdmin(String username) throws SQLException {
        return insertAndReturnId(
                "INSERT INTO app_user (username, password_hash, role) "
                + "VALUES ('" + username + "', 'test_hash', 'ADMIN') "
                + "RETURNING user_id"
        );
    }

    private int insertAndReturnId(String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            result.next();
            return result.getInt(1);
        }
    }

    private void assertSqlState(
            String sql,
            String expectedState,
            Object... parameters
    ) throws SQLException {

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }

            SQLException exception = assertThrows(
                    SQLException.class,
                    statement::executeUpdate
            );

            assertEquals(expectedState, exception.getSQLState());
        }
    }
}
