
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.dao.TableRequirementDAO;
import edu.najah.labmanagement.model.Laboratory;
import edu.najah.labmanagement.model.TableRequirement;
import java.sql.SQLException;
import java.util.List;

public class TableRequirementService {

    private final TableRequirementDAO tableRequirementDAO;
    private final LaboratoryDAO laboratoryDAO;
    private final AuthorizationService authorizationService;

    public TableRequirementService() {
        this.tableRequirementDAO = new TableRequirementDAO();
        this.laboratoryDAO = new LaboratoryDAO();
        this.authorizationService = new AuthorizationService();
    }

    public int addRequirement(
            int labId,
            int itemId,
            int requiredQuantity
    ) throws SQLException {

        authorizationService.requireAdmin();
        validateId(labId);
        validateId(itemId);
        validateQuantity(requiredQuantity);

        Laboratory laboratory = laboratoryDAO.getLaboratoryById(labId);

        if (laboratory == null) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        TableRequirement requirement = new TableRequirement(
                labId,
                itemId,
                requiredQuantity
        );

        return tableRequirementDAO.addRequirement(requirement);
    }

    public TableRequirement getRequirementById(int requirementId)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();
        validateId(requirementId);

        TableRequirement requirement =
                tableRequirementDAO.getRequirementById(requirementId);

        if (requirement == null) {
            throw new IllegalArgumentException("Requirement not found.");
        }

        authorizationService.requireLabAccess(requirement.getLabId());

        return requirement;
    }

    public List<TableRequirement> getRequirementsByLabId(int labId)
            throws SQLException {

        authorizationService.requireLabAccess(labId);

        Laboratory laboratory = laboratoryDAO.getLaboratoryById(labId);

        if (laboratory == null) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        return tableRequirementDAO.getRequirementsByLabId(labId);
    }

    public boolean updateRequirement(
            int requirementId,
            int itemId,
            int requiredQuantity
    ) throws SQLException {

        authorizationService.requireAdmin();
        validateId(requirementId);
        validateId(itemId);
        validateQuantity(requiredQuantity);

        TableRequirement existingRequirement =
                tableRequirementDAO.getRequirementById(requirementId);

        if (existingRequirement == null) {
            throw new IllegalArgumentException("Requirement not found.");
        }

        TableRequirement updatedRequirement = new TableRequirement(
                requirementId,
                existingRequirement.getLabId(),
                itemId,
                requiredQuantity
        );

        if (!tableRequirementDAO.updateRequirement(updatedRequirement)) {
            throw new IllegalArgumentException("Requirement not found.");
        }

        return true;
    }

    public boolean updateRequirementQuantity(
            int requirementId,
            int requiredQuantity
    ) throws SQLException {

        authorizationService.requireAdmin();
        validateId(requirementId);
        validateQuantity(requiredQuantity);

        if (!tableRequirementDAO.updateRequirementQuantity(
                requirementId,
                requiredQuantity
        )) {
            throw new IllegalArgumentException("Requirement not found.");
        }

        return true;
    }

    public boolean deleteRequirement(int requirementId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(requirementId);

        if (!tableRequirementDAO.deleteRequirement(requirementId)) {
            throw new IllegalArgumentException("Requirement not found.");
        }

        return true;
    }

    private void validateQuantity(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Required quantity must be greater than zero."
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
