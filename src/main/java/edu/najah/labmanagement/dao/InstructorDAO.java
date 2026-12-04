package edu.najah.labmanagement.dao;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.Instructor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InstructorDAO {

    public int addInstructor(Instructor instructor) throws SQLException {
        String sql = "INSERT INTO instructor (name) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, instructor.getName());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve instructor ID.");
    }

    public Instructor getInstructorById(int instructorId) throws SQLException {
        String sql = "SELECT * FROM instructor WHERE instructor_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, instructorId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToInstructor(resultSet);
                }
            }
        }

        return null;
    }

    public List<Instructor> getAllInstructors() throws SQLException {
        String sql = "SELECT * FROM instructor ORDER BY instructor_id";
        List<Instructor> instructors = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                instructors.add(mapResultSetToInstructor(resultSet));
            }
        }

        return instructors;
    }

    public boolean updateInstructor(Instructor instructor) throws SQLException {
        String sql = "UPDATE instructor SET name = ? WHERE instructor_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, instructor.getName());
            statement.setInt(2, instructor.getInstructorId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteInstructor(int instructorId) throws SQLException {
        String sql = "DELETE FROM instructor WHERE instructor_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, instructorId);

            return statement.executeUpdate() > 0;
        }
    }

    public List<Instructor> searchInstructors(String keyword) throws SQLException {
        String sql = "SELECT * FROM instructor WHERE name ILIKE ? ORDER BY instructor_id";
        List<Instructor> instructors = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    instructors.add(mapResultSetToInstructor(resultSet));
                }
            }
        }

        return instructors;
    }

    private Instructor mapResultSetToInstructor(ResultSet resultSet) throws SQLException {
        return new Instructor(
                resultSet.getInt("instructor_id"),
                resultSet.getString("name")
        );
    }
}