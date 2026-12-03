package edu.najah.labmanagement.dao;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.LabStaffAssignment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LabStaffAssignmentDAO {

    public int assignStaffToLab(int userId, int labId) throws SQLException {
        String sql = "INSERT INTO lab_staff_assignment (user_id, lab_id) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, userId);
            statement.setInt(2, labId);

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve assignment ID.");
    }

    public List<LabStaffAssignment> getAssignmentsByUserId(int userId) throws SQLException {
        String sql = "SELECT * FROM lab_staff_assignment WHERE user_id = ? ORDER BY assignment_id";
        List<LabStaffAssignment> assignments = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    assignments.add(mapResultSetToAssignment(resultSet));
                }
            }
        }

        return assignments;
    }

    public List<LabStaffAssignment> getAssignmentsByLabId(int labId) throws SQLException {
        String sql = "SELECT * FROM lab_staff_assignment WHERE lab_id = ? ORDER BY assignment_id";
        List<LabStaffAssignment> assignments = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, labId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    assignments.add(mapResultSetToAssignment(resultSet));
                }
            }
        }

        return assignments;
    }

    public boolean removeStaffFromLab(int userId, int labId) throws SQLException {
        String sql = "DELETE FROM lab_staff_assignment WHERE user_id = ? AND lab_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, labId);

            return statement.executeUpdate() > 0;
        }
    }

    private LabStaffAssignment mapResultSetToAssignment(ResultSet resultSet) throws SQLException {
        return new LabStaffAssignment(
                resultSet.getInt("assignment_id"),
                resultSet.getInt("user_id"),
                resultSet.getInt("lab_id")
        );
    }
}