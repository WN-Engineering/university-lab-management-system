
package edu.najah.labmanagement.dao;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.MaintenanceIssue;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceIssueDAO {

    public int addMaintenanceIssue(MaintenanceIssue issue) throws SQLException {
        String sql = """
                INSERT INTO maintenance_issue
                (table_id, item_id, description, reported_by_user_id)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, issue.getTableId());

            if (issue.getItemId() == null) {
                statement.setNull(2, java.sql.Types.INTEGER);
            } else {
                statement.setInt(2, issue.getItemId());
            }

            statement.setString(3, issue.getDescription());
            statement.setInt(4, issue.getReportedByUserId());

            statement.executeUpdate();

            try (ResultSet resultSet = statement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException("Failed to retrieve maintenance issue ID.");
    }

    public MaintenanceIssue getMaintenanceIssueById(int issueId) throws SQLException {
        String sql = "SELECT * FROM maintenance_issue WHERE issue_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, issueId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapResultSetToMaintenanceIssue(resultSet);
                }
            }
        }

        return null;
    }

    public List<MaintenanceIssue> getAllMaintenanceIssues() throws SQLException {
        String sql = "SELECT * FROM maintenance_issue ORDER BY reported_date DESC, issue_id DESC";
        List<MaintenanceIssue> issues = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                issues.add(mapResultSetToMaintenanceIssue(resultSet));
            }
        }

        return issues;
    }

    public List<MaintenanceIssue> getMaintenanceIssuesByTableId(int tableId) throws SQLException {
        String sql = "SELECT * FROM maintenance_issue WHERE table_id = ? ORDER BY reported_date DESC";
        List<MaintenanceIssue> issues = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, tableId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    issues.add(mapResultSetToMaintenanceIssue(resultSet));
                }
            }
        }

        return issues;
    }

    public List<MaintenanceIssue> getUnresolvedMaintenanceIssues() throws SQLException {
        String sql = "SELECT * FROM maintenance_issue WHERE is_resolved = FALSE ORDER BY reported_date DESC";
        List<MaintenanceIssue> issues = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                issues.add(mapResultSetToMaintenanceIssue(resultSet));
            }
        }

        return issues;
    }

    public boolean updateMaintenanceIssueDescription(int issueId, String description) throws SQLException {
        String sql = "UPDATE maintenance_issue SET description = ? WHERE issue_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, description);
            statement.setInt(2, issueId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean markMaintenanceIssueResolved(int issueId) throws SQLException {
        String sql = "UPDATE maintenance_issue SET is_resolved = TRUE WHERE issue_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, issueId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean reopenMaintenanceIssue(int issueId) throws SQLException {
        String sql = "UPDATE maintenance_issue SET is_resolved = FALSE WHERE issue_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, issueId);

            return statement.executeUpdate() > 0;
        }
    }

    public List<MaintenanceIssue> getMaintenanceIssuesByStaffId(int userId)
            throws SQLException {

        String sql = """
                SELECT mi.*
                FROM maintenance_issue mi
                JOIN lab_table lt ON mi.table_id = lt.table_id
                WHERE EXISTS (
                    SELECT 1
                    FROM lab_staff_assignment a
                    WHERE a.lab_id = lt.lab_id
                    AND a.user_id = ?
                )
                ORDER BY mi.reported_date DESC, mi.issue_id DESC
                """;

        List<MaintenanceIssue> issues = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    issues.add(mapResultSetToMaintenanceIssue(resultSet));
                }
            }
        }

        return issues;
    }

    public List<MaintenanceIssue> getUnresolvedMaintenanceIssuesByStaffId(
            int userId
    ) throws SQLException {

        String sql = """
                SELECT mi.*
                FROM maintenance_issue mi
                JOIN lab_table lt ON mi.table_id = lt.table_id
                WHERE mi.is_resolved = FALSE
                AND EXISTS (
                    SELECT 1
                    FROM lab_staff_assignment a
                    WHERE a.lab_id = lt.lab_id
                    AND a.user_id = ?
                )
                ORDER BY mi.reported_date DESC, mi.issue_id DESC
                """;

        List<MaintenanceIssue> issues = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    issues.add(mapResultSetToMaintenanceIssue(resultSet));
                }
            }
        }

        return issues;
    }

    private MaintenanceIssue mapResultSetToMaintenanceIssue(ResultSet resultSet)
            throws SQLException {

        Integer itemId = resultSet.getObject("item_id", Integer.class);
        Integer reportedByUserId = resultSet.getObject(
                "reported_by_user_id", Integer.class);

        return new MaintenanceIssue(
                resultSet.getInt("issue_id"),
                resultSet.getInt("table_id"),
                itemId,
                resultSet.getString("description"),
                resultSet.getDate("reported_date").toLocalDate(),
                resultSet.getBoolean("is_resolved"),
                reportedByUserId
        );
    }
}
