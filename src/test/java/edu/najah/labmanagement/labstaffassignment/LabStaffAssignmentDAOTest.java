package edu.najah.labmanagement.labstaffassignment;

import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.dao.LabStaffAssignmentDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.LabStaffAssignment;
import edu.najah.labmanagement.model.Laboratory;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LabStaffAssignmentDAOTest {

    private LabStaffAssignmentDAO assignmentDAO;
    private LaboratoryDAO laboratoryDAO;
    private AppUserDAO userDAO;

    private final List<int[]> createdAssignments = new ArrayList<>();
    private final List<Integer> createdLabIds = new ArrayList<>();
    private final List<Integer> createdUserIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        assignmentDAO = new LabStaffAssignmentDAO();
        laboratoryDAO = new LaboratoryDAO();
        userDAO = new AppUserDAO();
    }

    @AfterEach
    void tearDown() throws SQLException {
        for (int[] assignment : createdAssignments) {
            assignmentDAO.removeStaffFromLab(
                    assignment[0],
                    assignment[1]
            );
        }

        for (int labId : createdLabIds) {
            laboratoryDAO.deleteLaboratory(labId);
        }

        for (int userId : createdUserIds) {
            userDAO.deleteUser(userId);
        }
    }

    @Test
    void shouldAssignStaffToLabAndReturnGeneratedId() throws SQLException {
        int userId = addTestStaff();
        int labId = addTestLaboratory();

        int assignmentId = addTestAssignment(userId, labId);

        assertTrue(assignmentId > 0);

        List<LabStaffAssignment> assignments =
                assignmentDAO.getAssignmentsByUserId(userId);

        assertTrue(assignments.stream().anyMatch(
                assignment -> assignment.getAssignmentId() == assignmentId
        ));
    }

    @Test
    void shouldRetrieveAssignmentsFromBothSides() throws SQLException {
        int userId = addTestStaff();
        int firstLabId = addTestLaboratory();
        int secondLabId = addTestLaboratory();

        addTestAssignment(userId, firstLabId);
        addTestAssignment(userId, secondLabId);

        List<LabStaffAssignment> userAssignments =
                assignmentDAO.getAssignmentsByUserId(userId);

        List<LabStaffAssignment> firstLabAssignments =
                assignmentDAO.getAssignmentsByLabId(firstLabId);

        assertEquals(2, userAssignments.size());
        assertEquals(1, firstLabAssignments.size());
        assertEquals(userId, firstLabAssignments.get(0).getUserId());
    }

    @Test
    void shouldRejectDuplicateAssignment() throws SQLException {
        int userId = addTestStaff();
        int labId = addTestLaboratory();

        addTestAssignment(userId, labId);

        SQLException exception = assertThrows(
                SQLException.class,
                () -> assignmentDAO.assignStaffToLab(userId, labId)
        );

        assertEquals("23505", exception.getSQLState());
    }

    @Test
    void shouldRemoveStaffFromLab() throws SQLException {
        int userId = addTestStaff();
        int labId = addTestLaboratory();

        addTestAssignment(userId, labId);

        boolean removed =
                assignmentDAO.removeStaffFromLab(userId, labId);

        assertTrue(removed);

        List<LabStaffAssignment> assignments =
                assignmentDAO.getAssignmentsByUserId(userId);

        assertFalse(assignments.stream().anyMatch(
                assignment -> assignment.getLabId() == labId
        ));

        createdAssignments.removeIf(
                assignment -> assignment[0] == userId
                        && assignment[1] == labId
        );
    }

    private int addTestStaff() throws SQLException {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        int userId = userDAO.addUser(
                new AppUser(
                        "assignment_test_" + unique,
                        "test-password-hash",
                        "STAFF"
                )
        );

        createdUserIds.add(userId);
        return userId;
    }

    private int addTestLaboratory() throws SQLException {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        int labId = laboratoryDAO.addLaboratory(
                new Laboratory(
                        "Assignment Lab " + unique,
                        "A" + unique
                )
        );

        createdLabIds.add(labId);
        return labId;
    }

    private int addTestAssignment(int userId, int labId)
            throws SQLException {

        int assignmentId =
                assignmentDAO.assignStaffToLab(userId, labId);

        createdAssignments.add(new int[]{userId, labId});

        return assignmentId;
    }
}