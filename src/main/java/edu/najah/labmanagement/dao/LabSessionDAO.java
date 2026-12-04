
package edu.najah.labmanagement.dao;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.LabSession;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Date;
import java.sql.Time;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LabSessionDAO {

    public int addLabSession(LabSession session) throws SQLException {
        String sql = "INSERT INTO lab_session (lab_id, instructor_id, session_date, start_time, end_time) VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, session.getLabId());
            statement.setInt(2, session.getInstructorId());
            statement.setDate(3, Date.valueOf(session.getSessionDate()));
            statement.setTime(4, Time.valueOf(session.getStartTime()));
            statement.setTime(5, Time.valueOf(session.getEndTime()));

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve session ID.");
    }

    public LabSession getLabSessionById(int sessionId) throws SQLException {
        String sql = "SELECT * FROM lab_session WHERE session_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sessionId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToLabSession(resultSet);
                }
            }
        }

        return null;
    }

    public List<LabSession> getAllLabSessions() throws SQLException {
        String sql = "SELECT * FROM lab_session ORDER BY session_date, start_time";
        List<LabSession> sessions = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                sessions.add(mapResultSetToLabSession(resultSet));
            }
        }

        return sessions;
    }

    public List<LabSession> getLabSessionsByDate(LocalDate sessionDate) throws SQLException {
        String sql = "SELECT * FROM lab_session WHERE session_date = ? ORDER BY start_time";
        List<LabSession> sessions = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(sessionDate));

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(mapResultSetToLabSession(resultSet));
                }
            }
        }

        return sessions;
    }

    public List<LabSession> getLabSessionsByLabId(int labId) throws SQLException {
        String sql = "SELECT * FROM lab_session WHERE lab_id = ? ORDER BY session_date, start_time";
        List<LabSession> sessions = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, labId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(mapResultSetToLabSession(resultSet));
                }
            }
        }

        return sessions;
    }

    public List<LabSession> getLabSessionsByInstructorId(int instructorId) throws SQLException {
        String sql = "SELECT * FROM lab_session WHERE instructor_id = ? ORDER BY session_date, start_time";
        List<LabSession> sessions = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, instructorId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    sessions.add(mapResultSetToLabSession(resultSet));
                }
            }
        }

        return sessions;
    }

    public boolean updateLabSession(LabSession session) throws SQLException {
        String sql = "UPDATE lab_session SET lab_id = ?, instructor_id = ?, session_date = ?, start_time = ?, end_time = ? WHERE session_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, session.getLabId());
            statement.setInt(2, session.getInstructorId());
            statement.setDate(3, Date.valueOf(session.getSessionDate()));
            statement.setTime(4, Time.valueOf(session.getStartTime()));
            statement.setTime(5, Time.valueOf(session.getEndTime()));
            statement.setInt(6, session.getSessionId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteLabSession(int sessionId) throws SQLException {
        String sql = "DELETE FROM lab_session WHERE session_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sessionId);

            return statement.executeUpdate() > 0;
        }
    }

    private LabSession mapResultSetToLabSession(ResultSet resultSet) throws SQLException {
        return new LabSession(
                resultSet.getInt("session_id"),
                resultSet.getInt("lab_id"),
                resultSet.getInt("instructor_id"),
                resultSet.getDate("session_date").toLocalDate(),
                resultSet.getTime("start_time").toLocalTime(),
                resultSet.getTime("end_time").toLocalTime()
        );
    }
}
