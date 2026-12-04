
package edu.najah.labmanagement.dao;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.TableRequirement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TableRequirementDAO {

    public int addRequirement(TableRequirement requirement) throws SQLException {
        String sql = "INSERT INTO table_requirement (lab_id, item_id, required_quantity) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, requirement.getLabId());
            statement.setInt(2, requirement.getItemId());
            statement.setInt(3, requirement.getRequiredQuantity());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve requirement ID.");
    }

    public TableRequirement getRequirementById(int requirementId) throws SQLException {
        String sql = "SELECT * FROM table_requirement WHERE requirement_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, requirementId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToRequirement(resultSet);
                }
            }
        }

        return null;
    }

    public List<TableRequirement> getRequirementsByLabId(int labId) throws SQLException {
        String sql = "SELECT * FROM table_requirement WHERE lab_id = ? ORDER BY requirement_id";
        List<TableRequirement> requirements = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, labId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    requirements.add(mapResultSetToRequirement(resultSet));
                }
            }
        }

        return requirements;
    }

    public boolean updateRequirement(TableRequirement requirement) throws SQLException {
        String sql = "UPDATE table_requirement SET item_id = ?, required_quantity = ? WHERE requirement_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, requirement.getItemId());
            statement.setInt(2, requirement.getRequiredQuantity());
            statement.setInt(3, requirement.getRequirementId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateRequirementQuantity(int requirementId, int quantity) throws SQLException {
        String sql = "UPDATE table_requirement SET required_quantity = ? WHERE requirement_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, quantity);
            statement.setInt(2, requirementId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteRequirement(int requirementId) throws SQLException {
        String sql = "DELETE FROM table_requirement WHERE requirement_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, requirementId);

            return statement.executeUpdate() > 0;
        }
    }

    private TableRequirement mapResultSetToRequirement(ResultSet resultSet) throws SQLException {
        return new TableRequirement(
                resultSet.getInt("requirement_id"),
                resultSet.getInt("lab_id"),
                resultSet.getInt("item_id"),
                resultSet.getInt("required_quantity")
        );
    }
}
