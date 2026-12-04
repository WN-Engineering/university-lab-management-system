package edu.najah.labmanagement.maintenanceissue;

import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.dao.ItemDAO;
import edu.najah.labmanagement.dao.LabTableDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.dao.MaintenanceIssueDAO;
import edu.najah.labmanagement.database.TestDatabaseConnection;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.Item;
import edu.najah.labmanagement.model.LabTable;
import edu.najah.labmanagement.model.Laboratory;
import edu.najah.labmanagement.model.MaintenanceIssue;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MaintenanceIssueDAOTest {

    private MaintenanceIssueDAO issueDAO;
    private LaboratoryDAO laboratoryDAO;
    private LabTableDAO labTableDAO;
    private ItemDAO itemDAO;
    private AppUserDAO userDAO;

    private final List<Integer> createdIssueIds = new ArrayList<>();
    private final List<Integer> createdTableIds = new ArrayList<>();
    private final List<Integer> createdLabIds = new ArrayList<>();
    private final List<Integer> createdItemIds = new ArrayList<>();
    private final List<Integer> createdUserIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        issueDAO = new MaintenanceIssueDAO();
        laboratoryDAO = new LaboratoryDAO();
        labTableDAO = new LabTableDAO();
        itemDAO = new ItemDAO();
        userDAO = new AppUserDAO();
    }

    @AfterEach
    void tearDown() throws SQLException {
        try (Connection connection = TestDatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM maintenance_issue WHERE issue_id = ?"
             )) {

            for (int issueId : createdIssueIds) {
                statement.setInt(1, issueId);
                statement.executeUpdate();
            }
        }

        for (int tableId : createdTableIds) {
            labTableDAO.deleteLabTable(tableId);
        }

        for (int labId : createdLabIds) {
            laboratoryDAO.deleteLaboratory(labId);
        }

        for (int itemId : createdItemIds) {
            itemDAO.deleteItem(itemId);
        }

        for (int userId : createdUserIds) {
            userDAO.deleteUser(userId);
        }
    }

    @Test
    void shouldAddAndRetrieveMaintenanceIssue() throws SQLException {
        int issueId = addTestIssue(true);

        MaintenanceIssue result =
                issueDAO.getMaintenanceIssueById(issueId);

        assertNotNull(result);
        assertEquals(issueId, result.getIssueId());
        assertNotNull(result.getItemId());
        assertEquals("Test maintenance issue", result.getDescription());
        assertFalse(result.isResolved());
        assertNotNull(result.getReportedDate());
        assertNotNull(result.getReportedByUserId());
    }

    @Test
    void shouldAddIssueWithoutItem() throws SQLException {
        int issueId = addTestIssue(false);

        MaintenanceIssue result =
                issueDAO.getMaintenanceIssueById(issueId);

        assertNotNull(result);
        assertNull(result.getItemId());
    }

    @Test
    void shouldUpdateIssueDescription() throws SQLException {
        int issueId = addTestIssue(false);
        String updatedDescription = "Updated-" + UUID.randomUUID();

        boolean updated = issueDAO.updateMaintenanceIssueDescription(
                issueId,
                updatedDescription
        );

        assertTrue(updated);

        MaintenanceIssue result =
                issueDAO.getMaintenanceIssueById(issueId);

        assertEquals(updatedDescription, result.getDescription());
    }

    @Test
    void shouldResolveAndReopenIssue() throws SQLException {
        int issueId = addTestIssue(false);

        assertTrue(issueDAO.markMaintenanceIssueResolved(issueId));

        MaintenanceIssue resolvedIssue =
                issueDAO.getMaintenanceIssueById(issueId);

        assertTrue(resolvedIssue.isResolved());

        assertTrue(issueDAO.reopenMaintenanceIssue(issueId));

        MaintenanceIssue reopenedIssue =
                issueDAO.getMaintenanceIssueById(issueId);

        assertFalse(reopenedIssue.isResolved());
    }

    private int addTestIssue(boolean includeItem) throws SQLException {
        String unique = uniqueSuffix();

        int labId = laboratoryDAO.addLaboratory(
                new Laboratory(
                        "Issue Lab " + unique,
                        "M" + unique
                )
        );
        createdLabIds.add(labId);

        int tableId = labTableDAO.addLabTable(
                new LabTable("T-" + unique, labId)
        );
        createdTableIds.add(tableId);

        int userId = userDAO.addUser(
                new AppUser(
                        "issue_test_" + unique,
                        "test-password-hash",
                        "STAFF"
                )
        );
        createdUserIds.add(userId);

        Integer itemId = null;

        if (includeItem) {
            itemId = itemDAO.addItem(
                    new Item(
                            "Issue Item " + unique,
                            "Test item",
                            "piece"
                    )
            );
            createdItemIds.add(itemId);
        }

        int issueId = issueDAO.addMaintenanceIssue(
                new MaintenanceIssue(
                        tableId,
                        itemId,
                        "Test maintenance issue",
                        userId
                )
        );

        createdIssueIds.add(issueId);
        return issueId;
    }

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}