
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.LabTableDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.model.LabTable;
import edu.najah.labmanagement.model.Laboratory;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LabTableService {

    private final LabTableDAO labTableDAO;
    private final LaboratoryDAO laboratoryDAO;
    private final AuthorizationService authorizationService;

    public LabTableService() {
        this.labTableDAO = new LabTableDAO();
        this.laboratoryDAO = new LaboratoryDAO();
        this.authorizationService = new AuthorizationService();
    }

    public int addLabTable(String tableNumber, int labId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateTableNumber(tableNumber);
        validateId(labId);

        Laboratory laboratory = laboratoryDAO.getLaboratoryById(labId);

        if (laboratory == null) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        LabTable labTable = new LabTable(
                tableNumber.trim(),
                labId
        );

        return labTableDAO.addLabTable(labTable);
    }

    public LabTable getLabTableById(int tableId)
            throws SQLException {

        validateId(tableId);

        authorizationService.requireAuthenticatedUser();

        LabTable labTable = labTableDAO.getLabTableById(tableId);

        if (labTable == null) {
            throw new IllegalArgumentException("Lab table not found.");
        }

        authorizationService.requireLabAccess(labTable.getLabId());

        return labTable;
    }

    public List<LabTable> getLabTablesByLabId(int labId)
            throws SQLException {

        authorizationService.requireLabAccess(labId);

        Laboratory laboratory = laboratoryDAO.getLaboratoryById(labId);

        if (laboratory == null) {
            throw new IllegalArgumentException("Laboratory not found.");
        }

        return labTableDAO.getLabTablesByLabId(labId);
    }

    public List<LabTable> getAllLabTables()
            throws SQLException {

        authorizationService.requireAuthenticatedUser();

        List<Laboratory> laboratories =
                authorizationService.getAccessibleLaboratories();

        List<LabTable> labTables = new ArrayList<>();

        for (Laboratory laboratory : laboratories) {
            labTables.addAll(
                    labTableDAO.getLabTablesByLabId(laboratory.getLabId())
            );
        }

        return labTables;
    }

    public boolean updateLabTable(int tableId, String tableNumber)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(tableId);
        validateTableNumber(tableNumber);

        LabTable existingTable = labTableDAO.getLabTableById(tableId);

        if (existingTable == null) {
            throw new IllegalArgumentException("Lab table not found.");
        }

        LabTable updatedTable = new LabTable(
                tableId,
                tableNumber.trim(),
                existingTable.getLabId()
        );

        if (!labTableDAO.updateLabTable(updatedTable)) {
            throw new IllegalArgumentException("Lab table not found.");
        }

        return true;
    }

    public boolean deleteLabTable(int tableId)
            throws SQLException {

        authorizationService.requireAdmin();
        validateId(tableId);

        if (!labTableDAO.deleteLabTable(tableId)) {
            throw new IllegalArgumentException("Lab table not found.");
        }

        return true;
    }

    private void validateTableNumber(String tableNumber) {
        if (tableNumber == null || tableNumber.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Table number is required."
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
