
package edu.najah.labmanagement.report;

import edu.najah.labmanagement.config.DatabaseConnection;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.service.ReportService;
import edu.najah.labmanagement.util.SessionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import net.sf.jasperreports.engine.JRPrintElement;
import net.sf.jasperreports.engine.JRPrintFrame;
import net.sf.jasperreports.engine.JRPrintText;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JRPrintPage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReportAccessControlTest {

    private final ReportService reportService = new ReportService();

    private int staffId = -1;
    private int accessibleLabId = -1;
    private int inaccessibleLabId = -1;
    private int itemId = -1;
    private int accessibleTableId = -1;
    private int inaccessibleTableId = -1;

    private String accessibleLabName;
    private String inaccessibleLabName;
    private String itemName;
    private String accessibleIssueDescription;
    private String inaccessibleIssueDescription;

    @BeforeEach
    void setUp() throws Exception {
        SessionManager.clearSession();

        String uniqueId = UUID.randomUUID().toString()
                .replace("-", "");

        accessibleLabName = "A_LAB_" + uniqueId.substring(0, 8);
        inaccessibleLabName = "X_LAB_" + uniqueId.substring(0, 8);

        itemName = "ACCESS_CONTROL_ITEM_" + uniqueId;

        accessibleIssueDescription =
                "ACCESSIBLE_ISSUE_" + uniqueId;

        inaccessibleIssueDescription =
                "INACCESSIBLE_ISSUE_" + uniqueId;

        try (Connection connection = DatabaseConnection.getConnection()) {

            staffId = insertReturningId(
                    connection,
                    """
                    INSERT INTO app_user
                        (username, password_hash, role)
                    VALUES (?, ?, ?)
                    RETURNING user_id
                    """,
                    "report_access_" + uniqueId,
                    "test-password-hash",
                    "STAFF"
            );

            accessibleLabId = insertReturningId(
                    connection,
                    """
                    INSERT INTO laboratory (name, room_number)
                    VALUES (?, ?)
                    RETURNING lab_id
                    """,
                    accessibleLabName,
                    "11B1101"
            );

            inaccessibleLabId = insertReturningId(
                    connection,
                    """
                    INSERT INTO laboratory (name, room_number)
                    VALUES (?, ?)
                    RETURNING lab_id
                    """,
                    inaccessibleLabName,
                    "11B1201"
            );

            // The staff member is assigned to the first lab only.
            executeUpdate(
                    connection,
                    """
                    INSERT INTO lab_staff_assignment (user_id, lab_id)
                    VALUES (?, ?)
                    """,
                    staffId,
                    accessibleLabId
            );

            itemId = insertReturningId(
                    connection,
                    """
                    INSERT INTO item (name, description, unit)
                    VALUES (?, ?, ?)
                    RETURNING item_id
                    """,
                    itemName,
                    "Item used for report access-control testing.",
                    "piece"
            );

            // The same item is required by both laboratories.
            executeUpdate(
                    connection,
                    """
                    INSERT INTO table_requirement
                        (lab_id, item_id, required_quantity)
                    VALUES (?, ?, ?)
                    """,
                    accessibleLabId,
                    itemId,
                    5
            );

            executeUpdate(
                    connection,
                    """
                    INSERT INTO table_requirement
                        (lab_id, item_id, required_quantity)
                    VALUES (?, ?, ?)
                    """,
                    inaccessibleLabId,
                    itemId,
                    10
            );

            accessibleTableId = insertReturningId(
                    connection,
                    """
                    INSERT INTO lab_table (table_number, lab_id)
                    VALUES (?, ?)
                    RETURNING table_id
                    """,
                    "TABLE_A_" + uniqueId.substring(0, 12),
                    accessibleLabId
            );

            inaccessibleTableId = insertReturningId(
                    connection,
                    """
                    INSERT INTO lab_table (table_number, lab_id)
                    VALUES (?, ?)
                    RETURNING table_id
                    """,
                    "TABLE_B_" + uniqueId.substring(0, 12),
                    inaccessibleLabId
            );

            executeUpdate(
                    connection,
                    """
                    INSERT INTO maintenance_issue
                        (table_id, item_id, description, reported_by_user_id)
                    VALUES (?, ?, ?, ?)
                    """,
                    accessibleTableId,
                    itemId,
                    accessibleIssueDescription,
                    staffId
            );

            executeUpdate(
                    connection,
                    """
                    INSERT INTO maintenance_issue
                        (table_id, item_id, description, reported_by_user_id)
                    VALUES (?, ?, ?, ?)
                    """,
                    inaccessibleTableId,
                    itemId,
                    inaccessibleIssueDescription,
                    staffId
            );
        }

        SessionManager.setCurrentUser(
                new AppUser(
                        staffId,
                        "report_access_test",
                        null,
                        "STAFF",
                        null
                )
        );
    }

    @AfterEach
    void tearDown() throws SQLException {
        SessionManager.clearSession();

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Delete dependent records before their parent records.
            if (accessibleTableId > 0) {
                deleteById(
                        connection,
                        "maintenance_issue",
                        "table_id",
                        accessibleTableId
                );
            }

            if (inaccessibleTableId > 0) {
                deleteById(
                        connection,
                        "maintenance_issue",
                        "table_id",
                        inaccessibleTableId
                );
            }

            if (accessibleLabId > 0) {
                deleteById(
                        connection,
                        "table_requirement",
                        "lab_id",
                        accessibleLabId
                );
            }

            if (inaccessibleLabId > 0) {
                deleteById(
                        connection,
                        "table_requirement",
                        "lab_id",
                        inaccessibleLabId
                );
            }

            if (accessibleTableId > 0) {
                deleteById(
                        connection,
                        "lab_table",
                        "table_id",
                        accessibleTableId
                );
            }

            if (inaccessibleTableId > 0) {
                deleteById(
                        connection,
                        "lab_table",
                        "table_id",
                        inaccessibleTableId
                );
            }

            if (staffId > 0) {
                deleteById(
                        connection,
                        "lab_staff_assignment",
                        "user_id",
                        staffId
                );
            }

            if (accessibleLabId > 0) {
                deleteById(
                        connection,
                        "laboratory",
                        "lab_id",
                        accessibleLabId
                );
            }

            if (inaccessibleLabId > 0) {
                deleteById(
                        connection,
                        "laboratory",
                        "lab_id",
                        inaccessibleLabId
                );
            }

            if (itemId > 0) {
                deleteById(
                        connection,
                        "item",
                        "item_id",
                        itemId
                );
            }

            if (staffId > 0) {
                deleteById(
                        connection,
                        "app_user",
                        "user_id",
                        staffId
                );
            }
        }
    }

    @Test
    void staffShouldOnlySeeAccessibleLaboratoryDataInAllReports()
            throws Exception {

        assertReportAccess(
                "LaboratoryReport.jrxml",
                accessibleLabName,
                inaccessibleLabName
        );

        assertReportAccess(
                "ItemsReport.jrxml",
                accessibleLabName,
                inaccessibleLabName
        );

        assertReportAccess(
                "MaintenanceIssuesReport.jrxml",
                accessibleIssueDescription,
                inaccessibleIssueDescription
        );
    }

    private void assertReportAccess(
            String reportFileName,
            String expectedText,
            String forbiddenText
    ) throws Exception {

        JasperPrint jasperPrint = reportService.generateReport(
                reportFileName,
                Map.of()
        );

        String reportText = extractReportText(jasperPrint);

        assertTrue(
                reportText.contains(expectedText),
                reportFileName
                        + " should contain accessible data: "
                        + expectedText
        );

        assertFalse(
                reportText.contains(forbiddenText),
                reportFileName
                        + " must not contain inaccessible data: "
                        + forbiddenText
        );
    }

    private String extractReportText(JasperPrint jasperPrint) {
        StringBuilder text = new StringBuilder();

        for (JRPrintPage page : jasperPrint.getPages()) {
            for (JRPrintElement element : page.getElements()) {
                appendElementText(element, text);
            }
        }

        return text.toString();
    }

    private void appendElementText(
            JRPrintElement element,
            StringBuilder text
    ) {

        if (element instanceof JRPrintText printText) {
            text.append(printText.getFullText());
        }

        if (element instanceof JRPrintFrame printFrame) {
            for (JRPrintElement child : printFrame.getElements()) {
                appendElementText(child, text);
            }
        }
    }

    private int insertReturningId(
            Connection connection,
            String sql,
            Object... parameters
    ) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            setParameters(statement, parameters);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        }

        throw new SQLException(
                "Failed to retrieve generated database ID."
        );
    }

    private void executeUpdate(
            Connection connection,
            String sql,
            Object... parameters
    ) throws SQLException {

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            setParameters(statement, parameters);
            statement.executeUpdate();
        }
    }

    private void setParameters(
            PreparedStatement statement,
            Object... parameters
    ) throws SQLException {

        for (int i = 0; i < parameters.length; i++) {
            statement.setObject(i + 1, parameters[i]);
        }
    }

    private void deleteById(
            Connection connection,
            String tableName,
            String columnName,
            int id
    ) throws SQLException {

        String sql = "DELETE FROM " + tableName
                + " WHERE " + columnName + " = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }
}
