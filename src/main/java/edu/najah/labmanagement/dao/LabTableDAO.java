
package edu.najah.labmanagement.dao;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.LabTable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LabTableDAO {

    public int addLabTable(LabTable labTable) throws SQLException {
        String sql = "INSERT INTO lab_table (table_number, lab_id) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, labTable.getTableNumber());
            statement.setInt(2, labTable.getLabId());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve lab table ID.");
    }

    public LabTable getLabTableById(int tableId) throws SQLException {
        String sql = "SELECT * FROM lab_table WHERE table_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, tableId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToLabTable(resultSet);
                }
            }
        }

        return null;
    }

    public List<LabTable> getLabTablesByLabId(int labId) throws SQLException {
        String sql = "SELECT * FROM lab_table WHERE lab_id = ? ORDER BY table_id";
        List<LabTable> labTables = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, labId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    labTables.add(mapResultSetToLabTable(resultSet));
                }
            }
        }

        return labTables;
    }

    public List<LabTable> getAllLabTables() throws SQLException {
        String sql = "SELECT * FROM lab_table ORDER BY table_id";
        List<LabTable> labTables = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                labTables.add(mapResultSetToLabTable(resultSet));
            }
        }

        return labTables;
    }

    public boolean updateLabTable(LabTable labTable) throws SQLException {
        String sql = "UPDATE lab_table SET table_number = ? WHERE table_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, labTable.getTableNumber());
            statement.setInt(2, labTable.getTableId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteLabTable(int tableId) throws SQLException {
        String sql = "DELETE FROM lab_table WHERE table_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, tableId);

            return statement.executeUpdate() > 0;
        }
    }

    private LabTable mapResultSetToLabTable(ResultSet resultSet) throws SQLException {
        return new LabTable(
                resultSet.getInt("table_id"),
                resultSet.getString("table_number"),
                resultSet.getInt("lab_id")
        );
    }
}
