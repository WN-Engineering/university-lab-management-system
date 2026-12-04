
package edu.najah.labmanagement.maintenanceissue;

import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.dao.LabStaffAssignmentDAO;
import edu.najah.labmanagement.dao.LabTableDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.dao.MaintenanceIssueDAO;
import edu.najah.labmanagement.database.TestDatabaseConnection;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.LabTable;
import edu.najah.labmanagement.model.Laboratory;
import edu.najah.labmanagement.service.MaintenanceIssueService;
import edu.najah.labmanagement.util.SessionManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MaintenanceIssueServiceTest {

    private final MaintenanceIssueService service =
            new MaintenanceIssueService();

    private final MaintenanceIssueDAO issueDAO =
            new MaintenanceIssueDAO();

    private final AppUserDAO userDAO = new AppUserDAO();
    private final LaboratoryDAO laboratoryDAO = new LaboratoryDAO();
    private final LabTableDAO labTableDAO = new LabTableDAO();
    private final LabStaffAssignmentDAO assignmentDAO =
            new LabStaffAssignmentDAO();

    private final List<Integer> createdIssueIds = new ArrayList<>();

    private int firstStaffId;
    private int secondStaffId;
    private int labId;
    private int tableId;

    @BeforeEach
    void setUp() throws SQLException {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        firstStaffId = userDAO.addUser(
                new AppUser("staff1_" + unique, "test-hash", "STAFF")
        );

        secondStaffId = userDAO.addUser(
                new AppUser("staff2_" + unique, "test-hash", "STAFF")
        );

        labId = laboratoryDAO.addLaboratory(
                new Laboratory("IssueLab-" + unique, "Room-" + unique)
        );

        tableId = labTableDAO.addLabTable(
                new LabTable("Table-" + unique, labId)
        );

        assignmentDAO.assignStaffToLab(firstStaffId, labId);
        assignmentDAO.assignStaffToLab(secondStaffId, labId);
    }

    @AfterEach
    void tearDown() throws SQLException {
        SessionManager.clearSession();

        try (Connection connection = TestDatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "DELETE FROM maintenance_issue WHERE issue_id = ?"
             )) {

            for (int issueId : createdIssueIds) {
                statement.setInt(1, issueId);
                statement.executeUpdate();
            }
        }

        assignmentDAO.removeStaffFromLab(firstStaffId, labId);
        assignmentDAO.removeStaffFromLab(secondStaffId, labId);

        labTableDAO.deleteLabTable(tableId);
        laboratoryDAO.deleteLaboratory(labId);

        userDAO.deleteUser(firstStaffId);
        userDAO.deleteUser(secondStaffId);
    }

    @Test
    void staffCanEditOwnIssueButCannotEditAnotherStaffIssue()
            throws SQLException {

        SessionManager.setCurrentUser(
                new AppUser(firstStaffId, "staff1", null, "STAFF", null)
        );

        int ownIssueId = reportIssue("My issue");

        SessionManager.setCurrentUser(
                new AppUser(secondStaffId, "staff2", null, "STAFF", null)
        );

        int otherIssueId = reportIssue("Other issue");

        assertTrue(
                service.updateMaintenanceIssueDescription(
                        otherIssueId,
                        "Updated by reporter"
                )
        );

        assertThrows(
                SecurityException.class,
                () -> service.updateMaintenanceIssueDescription(
                        ownIssueId,
                        "Unauthorized update"
                )
        );

        assertEquals(
                "Updated by reporter",
                issueDAO.getMaintenanceIssueById(otherIssueId).getDescription()
        );
    }

    @Test
    void staffCannotResolveOrReopenIssues() throws SQLException {
        SessionManager.setCurrentUser(
                new AppUser(firstStaffId, "staff1", null, "STAFF", null)
        );

        int issueId = reportIssue("Issue for status test");

        assertThrows(
                SecurityException.class,
                () -> service.markMaintenanceIssueResolved(issueId)
        );

        assertThrows(
                SecurityException.class,
                () -> service.reopenMaintenanceIssue(issueId)
        );
    }

    @Test
    void adminCanResolveAndReopenIssues() throws SQLException {
        SessionManager.setCurrentUser(
                new AppUser(firstStaffId, "staff1", null, "STAFF", null)
        );

        int issueId = reportIssue("Issue for admin");

        SessionManager.setCurrentUser(
                new AppUser(0, "admin", null, "ADMIN", null)
        );

        assertTrue(service.markMaintenanceIssueResolved(issueId));
        assertTrue(
                issueDAO.getMaintenanceIssueById(issueId).isResolved()
        );

        assertTrue(service.reopenMaintenanceIssue(issueId));
        assertFalse(
                issueDAO.getMaintenanceIssueById(issueId).isResolved()
        );
    }

    private int reportIssue(String description) throws SQLException {
        int issueId = service.reportMaintenanceIssue(
                tableId,
                null,
                description
        );

        createdIssueIds.add(issueId);
        return issueId;
    }
}
