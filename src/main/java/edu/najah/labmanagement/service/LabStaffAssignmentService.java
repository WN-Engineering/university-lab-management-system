
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.LabStaffAssignmentDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.dao.AppUserDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.LabStaffAssignment;
import java.sql.SQLException;
import java.util.List;

public class LabStaffAssignmentService {

    private final LabStaffAssignmentDAO assignmentDAO;
    private final AppUserDAO appUserDAO;
    private final LaboratoryDAO laboratoryDAO;
    private final AuthorizationService authorizationService;

    public LabStaffAssignmentService() {
        this.assignmentDAO = new LabStaffAssignmentDAO();
        this.appUserDAO = new AppUserDAO();
        this.laboratoryDAO = new LaboratoryDAO();
        this.authorizationService = new AuthorizationService();
    }

    public int assignStaffToLab(int userId, int labId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateIds(userId, labId);

        AppUser user = appUserDAO.getUserById(userId);

        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        if (!"STAFF".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Only STAFF users can be assigned to laboratories."
            );
        }

        if (laboratoryDAO.getLaboratoryById(labId) == null) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        try {
            return assignmentDAO.assignStaffToLab(userId, labId);
        } catch (SQLException e) {
            if ("23505".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "This staff member is already assigned to this laboratory."
                );
            }

            throw e;
        }
    }

    public boolean removeStaffFromLab(int userId, int labId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateIds(userId, labId);

        if (appUserDAO.getUserById(userId) == null) {
            throw new IllegalArgumentException("User not found.");
        }

        if (laboratoryDAO.getLaboratoryById(labId) == null) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        if (!assignmentDAO.removeStaffFromLab(userId, labId)) {
            throw new IllegalArgumentException(
                    "Staff assignment not found."
            );
        }

        return true;
    }

    public List<LabStaffAssignment> getAssignmentsByUserId(int userId)
            throws SQLException {

        AppUser currentUser =
                authorizationService.requireAuthenticatedUser();

        validateId(userId);

        if (!"ADMIN".equals(currentUser.getRole())
                && currentUser.getUserId() != userId) {
            throw new SecurityException(
                    "You can only view your own assignments."
            );
        }

        AppUser user = appUserDAO.getUserById(userId);

        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }

        if (!"STAFF".equals(user.getRole())) {
            throw new IllegalArgumentException(
                    "Assignments are only available for STAFF users."
            );
        }

        return assignmentDAO.getAssignmentsByUserId(userId);
    }

    public List<LabStaffAssignment> getAssignmentsByLabId(int labId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(labId);

        if (laboratoryDAO.getLaboratoryById(labId) == null) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        return assignmentDAO.getAssignmentsByLabId(labId);
    }

    private void validateIds(int userId, int labId) {
        validateId(userId);
        validateId(labId);
    }

    private void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID must be greater than zero."
            );
        }
    }
}
