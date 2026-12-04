
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.model.AppUser;
import edu.najah.labmanagement.model.Laboratory;
import java.sql.SQLException;
import java.util.List;

public class LaboratoryService {

    private final LaboratoryDAO laboratoryDAO;
    private final AuthorizationService authorizationService;

    public LaboratoryService() {
        this.laboratoryDAO = new LaboratoryDAO();
        this.authorizationService = new AuthorizationService();
    }

    public int addLaboratory(String name, String roomNumber)
            throws SQLException {

        authorizationService.requireAdmin();
        validateLaboratoryData(name, roomNumber);

        Laboratory laboratory = new Laboratory(
                name.trim(),
                roomNumber.trim()
        );

        return laboratoryDAO.addLaboratory(laboratory);
    }

    public Laboratory getLaboratoryById(int labId)
            throws SQLException {

        authorizationService.requireLabAccess(labId);

        Laboratory laboratory = laboratoryDAO.getLaboratoryById(labId);

        if (laboratory == null) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        return laboratory;
    }

    public List<Laboratory> getAllLaboratories()
            throws SQLException {

        return authorizationService.getAccessibleLaboratories();
    }

    public boolean updateLaboratory(int labId, String name, String roomNumber)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(labId);
        validateLaboratoryData(name, roomNumber);

        Laboratory laboratory = new Laboratory(
                labId,
                name.trim(),
                roomNumber.trim()
        );

        if (!laboratoryDAO.updateLaboratory(laboratory)) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        return true;
    }

    public boolean deleteLaboratory(int labId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(labId);

        if (!laboratoryDAO.deleteLaboratory(labId)) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        return true;
    }

    public List<Laboratory> searchLaboratories(String keyword)
            throws SQLException {

        authorizationService.requireAuthenticatedUser();

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty."
            );
        }

        String searchTerm = keyword.trim().toLowerCase();

        return authorizationService.getAccessibleLaboratories()
                .stream()
                .filter(laboratory ->
                        laboratory.getName().toLowerCase().contains(searchTerm)
                        || laboratory.getRoomNumber().toLowerCase().contains(searchTerm)
                )
                .toList();
    }

    private void validateLaboratoryData(String name, String roomNumber) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Laboratory name is required."
            );
        }

        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Room number is required."
            );
        }
    }

    private void validateId(int labId) {
        if (labId <= 0) {
            throw new IllegalArgumentException(
                    "Laboratory ID must be greater than zero."
            );
        }
    }
}
