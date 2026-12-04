
package edu.najah.labmanagement.labstaffassignment;

import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.dao.LabStaffAssignmentDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.Laboratory;
import edu.najah.labmanagement.model.LabStaffAssignment;
import edu.najah.labmanagement.service.LabStaffAssignmentService;
import edu.najah.labmanagement.util.SessionManager;
import java.sql.SQLException;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LabStaffAssignmentServiceTest {

    private final AppUserDAO userDAO = new AppUserDAO();
    private final LaboratoryDAO laboratoryDAO = new LaboratoryDAO();
    private final LabStaffAssignmentDAO assignmentDAO =
            new LabStaffAssignmentDAO();
    private final LabStaffAssignmentService service =
            new LabStaffAssignmentService();

    private int staffId;
    private int labId;

    @BeforeEach
    void setUp() throws SQLException {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        staffId = userDAO.addUser(
                new AppUser("staff_" + UUID.randomUUID(), "test-hash", "STAFF")
        );

        labId = laboratoryDAO.addLaboratory(
                new Laboratory("Lab-" + unique, "Room-" + unique)
        );

        SessionManager.setCurrentUser(
                new AppUser(0, "admin", null, "ADMIN", null)
        );
    }

    @AfterEach
    void tearDown() throws SQLException {
        SessionManager.clearSession();
        assignmentDAO.removeStaffFromLab(staffId, labId);
        laboratoryDAO.deleteLaboratory(labId);
        userDAO.deleteUser(staffId);
    }

    @Test
    void adminCanAssignStaffToLaboratory() throws SQLException {
        int assignmentId = service.assignStaffToLab(staffId, labId);

        assertTrue(assignmentId > 0);
        assertEquals(1, service.getAssignmentsByLabId(labId).size());
    }

    @Test
    void staffCannotAssignOtherStaff() {
        SessionManager.setCurrentUser(
                new AppUser(staffId, "staff", null, "STAFF", null)
        );

        assertThrows(
                SecurityException.class,
                () -> service.assignStaffToLab(staffId, labId)
        );
    }

    @Test
    void duplicateAssignmentIsRejected() throws SQLException {
        service.assignStaffToLab(staffId, labId);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.assignStaffToLab(staffId, labId)
        );
    }
}
