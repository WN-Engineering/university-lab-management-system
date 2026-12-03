
package edu.najah.labmanagement.dao;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.Laboratory;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LaboratoryDAO {

    public int addLaboratory(Laboratory laboratory) throws SQLException {
        String sql = "INSERT INTO laboratory (name, room_number) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, laboratory.getName());
            statement.setString(2, laboratory.getRoomNumber());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve laboratory ID.");
    }

    public Laboratory getLaboratoryById(int labId) throws SQLException {
        String sql = "SELECT * FROM laboratory WHERE lab_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, labId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToLaboratory(resultSet);
                }
            }
        }

        return null;
    }

    public List<Laboratory> getAllLaboratories() throws SQLException {
        String sql = "SELECT * FROM laboratory ORDER BY lab_id";
        List<Laboratory> laboratories = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                laboratories.add(mapResultSetToLaboratory(resultSet));
            }
        }

        return laboratories;
    }

    public boolean updateLaboratory(Laboratory laboratory) throws SQLException {
        String sql = "UPDATE laboratory SET name = ?, room_number = ? WHERE lab_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, laboratory.getName());
            statement.setString(2, laboratory.getRoomNumber());
            statement.setInt(3, laboratory.getLabId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteLaboratory(int labId) throws SQLException {
        String sql = "DELETE FROM laboratory WHERE lab_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, labId);

            return statement.executeUpdate() > 0;
        }
    }

    public List<Laboratory> searchLaboratories(String keyword) throws SQLException {
        String sql = "SELECT * FROM laboratory WHERE name ILIKE ? OR room_number ILIKE ? ORDER BY lab_id";
        List<Laboratory> laboratories = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            String searchPattern = "%" + keyword + "%";
            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    laboratories.add(mapResultSetToLaboratory(resultSet));
                }
            }
        }

        return laboratories;
    }

    private Laboratory mapResultSetToLaboratory(ResultSet resultSet) throws SQLException {
        return new Laboratory(
                resultSet.getInt("lab_id"),
                resultSet.getString("name"),
                resultSet.getString("room_number")
        );
    }
    
    public List<Laboratory> getLaboratoriesByStaffId(int userId) throws SQLException {
        String sql = """
                SELECT l.*
                FROM laboratory l
                JOIN lab_staff_assignment a ON l.lab_id = a.lab_id
                WHERE a.user_id = ?
                ORDER BY l.lab_id
                """;

        List<Laboratory> laboratories = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    laboratories.add(mapResultSetToLaboratory(resultSet));
                }
            }
        }

        return laboratories;
    }

}
