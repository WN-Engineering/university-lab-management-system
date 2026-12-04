
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.LabTableDAO;
import edu.najah.labmanagement.dao.MaintenanceIssueDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.LabTable;
import edu.najah.labmanagement.model.MaintenanceIssue;
import java.sql.SQLException;
import java.util.List;

public class MaintenanceIssueService {

    private final MaintenanceIssueDAO maintenanceIssueDAO;
    private final LabTableDAO labTableDAO;
    private final AuthorizationService authorizationService;

    public MaintenanceIssueService() {
        this.maintenanceIssueDAO = new MaintenanceIssueDAO();
        this.labTableDAO = new LabTableDAO();
        this.authorizationService = new AuthorizationService();
    }

    public int reportMaintenanceIssue(
            int tableId,
            Integer itemId,
            String description
    ) throws SQLException {

        AppUser user = authorizationService.requireAuthenticatedUser();

        validateId(tableId);
        validateDescription(description);

        if (itemId != null) {
            validateId(itemId);
        }

        LabTable labTable = getLabTable(tableId);

        authorizationService.requireLabAccess(labTable.getLabId());

        MaintenanceIssue issue = new MaintenanceIssue(
                tableId,
                itemId,
                description.trim(),
                user.getUserId()
        );

        return maintenanceIssueDAO.addMaintenanceIssue(issue);
    }

    public MaintenanceIssue getMaintenanceIssueById(int issueId)
            throws SQLException {

        return getAccessibleIssue(issueId);
    }

    public List<MaintenanceIssue> getAllMaintenanceIssues()
            throws SQLException {

        AppUser user = authorizationService.requireAuthenticatedUser();

        if ("ADMIN".equals(user.getRole())) {
            return maintenanceIssueDAO.getAllMaintenanceIssues();
        }

        if ("STAFF".equals(user.getRole())) {
            return maintenanceIssueDAO.getMaintenanceIssuesByStaffId(
                    user.getUserId()
            );
        }

        throw new SecurityException("Invalid user role.");
    }

    public List<MaintenanceIssue> getMaintenanceIssuesByTableId(int tableId)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();
        validateId(tableId);

        LabTable labTable = getLabTable(tableId);

        authorizationService.requireLabAccess(labTable.getLabId());

        return maintenanceIssueDAO.getMaintenanceIssuesByTableId(tableId);
    }

    public List<MaintenanceIssue> getUnresolvedMaintenanceIssues()
            throws SQLException {

        AppUser user = authorizationService.requireAuthenticatedUser();

        if ("ADMIN".equals(user.getRole())) {
            return maintenanceIssueDAO.getUnresolvedMaintenanceIssues();
        }

        if ("STAFF".equals(user.getRole())) {
            return maintenanceIssueDAO
                    .getUnresolvedMaintenanceIssuesByStaffId(
                            user.getUserId()
                    );
        }

        throw new SecurityException("Invalid user role.");
    }

    public boolean updateMaintenanceIssueDescription(
            int issueId,
            String description
    ) throws SQLException {

        validateDescription(description);

        AppUser user = authorizationService.requireAuthenticatedUser();

        MaintenanceIssue issue = getAccessibleIssue(issueId);

        if ("STAFF".equals(user.getRole())) {
            if (issue.getReportedByUserId() == null
                    || issue.getReportedByUserId() != user.getUserId()) {
                throw new SecurityException(
                        "You can only edit issues reported by you."
                );
            }
        } else if (!"ADMIN".equals(user.getRole())) {
            throw new SecurityException("Invalid user role.");
        }

        if (!maintenanceIssueDAO.updateMaintenanceIssueDescription(
                issueId,
                description.trim()
        )) {
            throw new IllegalArgumentException(
                    "Maintenance issue not found."
            );
        }

        return true;
    }

    public boolean markMaintenanceIssueResolved(int issueId)
            throws SQLException {

        authorizationService.requireAdmin();
        getAccessibleIssue(issueId);

        if (!maintenanceIssueDAO.markMaintenanceIssueResolved(issueId)) {
            throw new IllegalArgumentException(
                    "Maintenance issue not found."
            );
        }

        return true;
    }

    public boolean reopenMaintenanceIssue(int issueId)
            throws SQLException {

        authorizationService.requireAdmin();
        getAccessibleIssue(issueId);

        if (!maintenanceIssueDAO.reopenMaintenanceIssue(issueId)) {
            throw new IllegalArgumentException(
                    "Maintenance issue not found."
            );
        }

        return true;
    }

    private MaintenanceIssue getAccessibleIssue(int issueId)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();
        validateId(issueId);

        MaintenanceIssue issue =
                maintenanceIssueDAO.getMaintenanceIssueById(issueId);

        if (issue == null) {
            throw new IllegalArgumentException(
                    "Maintenance issue not found."
            );
        }

        LabTable labTable = getLabTable(issue.getTableId());

        authorizationService.requireLabAccess(labTable.getLabId());

        return issue;
    }

    private LabTable getLabTable(int tableId) throws SQLException {

        LabTable labTable = labTableDAO.getLabTableById(tableId);

        if (labTable == null) {
            throw new IllegalArgumentException("Lab table not found.");
        }

        return labTable;
    }

    private void validateDescription(String description) {

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Issue description is required."
            );
        }
    }

    private void validateId(int id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID must be greater than zero."
            );
        }
    }
}
