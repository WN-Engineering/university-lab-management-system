
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.LabStaffAssignmentDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.LabStaffAssignment;
import edu.najah.labmanagement.model.Laboratory;
import edu.najah.labmanagement.util.SessionManager;
import java.sql.SQLException;
import java.util.List;

public class AuthorizationService {

    private final LabStaffAssignmentDAO labStaffAssignmentDAO;
    private final LaboratoryDAO laboratoryDAO;

    public AuthorizationService() {
        this.labStaffAssignmentDAO = new LabStaffAssignmentDAO();
        this.laboratoryDAO = new LaboratoryDAO();
    }

    public AppUser requireAuthenticatedUser() {
        AppUser user = SessionManager.getCurrentUser();

        if (user == null) {
            throw new SecurityException("Authentication required.");
        }

        return user;
    }

    public AppUser requireAdmin() {
        AppUser user = requireAuthenticatedUser();

        if (!"ADMIN".equals(user.getRole())) {
            throw new SecurityException("Admin access required.");
        }

        return user;
    }

    public void requireLabAccess(int labId) throws SQLException {
        if (labId <= 0) {
            throw new IllegalArgumentException(
                    "Laboratory ID must be greater than zero."
            );
        }

        AppUser user = requireAuthenticatedUser();

        if ("ADMIN".equals(user.getRole())) {
            return;
        }

        if (!"STAFF".equals(user.getRole())) {
            throw new SecurityException("Invalid user role.");
        }

        List<LabStaffAssignment> assignments =
                labStaffAssignmentDAO.getAssignmentsByUserId(user.getUserId());

        boolean hasAccess = assignments.stream()
                .anyMatch(assignment -> assignment.getLabId() == labId);

        if (!hasAccess) {
            throw new SecurityException(
                    "You do not have access to this laboratory."
            );
        }
    }

    public List<Laboratory> getAccessibleLaboratories() throws SQLException {
        AppUser user = requireAuthenticatedUser();

        if ("ADMIN".equals(user.getRole())) {
            return laboratoryDAO.getAllLaboratories();
        }

        if (!"STAFF".equals(user.getRole())) {
            throw new SecurityException("Invalid user role.");
        }

        return laboratoryDAO.getLaboratoriesByStaffId(user.getUserId());
    }
}
