
package edu.najah.labmanagement.dao;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.Item;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public int addItem(Item item) throws SQLException {
        String sql = "INSERT INTO item (name, description, unit) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, item.getName());
            statement.setString(2, item.getDescription());
            statement.setString(3, item.getUnit());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve item ID.");
    }

    public Item getItemById(int itemId) throws SQLException {
        String sql = "SELECT * FROM item WHERE item_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, itemId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToItem(resultSet);
                }
            }
        }

        return null;
    }

    public List<Item> getAllItems() throws SQLException {
        String sql = "SELECT * FROM item ORDER BY item_id";
        List<Item> items = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                items.add(mapResultSetToItem(resultSet));
            }
        }

        return items;
    }

    public boolean updateItem(Item item) throws SQLException {
        String sql = "UPDATE item SET name = ?, description = ?, unit = ? WHERE item_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, item.getName());
            statement.setString(2, item.getDescription());
            statement.setString(3, item.getUnit());
            statement.setInt(4, item.getItemId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteItem(int itemId) throws SQLException {
        String sql = "DELETE FROM item WHERE item_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, itemId);

            return statement.executeUpdate() > 0;
        }
    }

    public List<Item> searchItems(String keyword) throws SQLException {
        String sql = "SELECT * FROM item WHERE name ILIKE ? OR description ILIKE ? ORDER BY item_id";
        List<Item> items = new ArrayList<>();
        String searchPattern = "%" + keyword + "%";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, searchPattern);
            statement.setString(2, searchPattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    items.add(mapResultSetToItem(resultSet));
                }
            }
        }

        return items;
    }

    private Item mapResultSetToItem(ResultSet resultSet) throws SQLException {
        return new Item(
                resultSet.getInt("item_id"),
                resultSet.getString("name"),
                resultSet.getString("description"),
                resultSet.getString("unit")
        );
    }
}
