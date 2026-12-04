package edu.najah.labmanagement.labtable;

import edu.najah.labmanagement.dao.LabTableDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.model.LabTable;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LabTableDAOTest {

    private LabTableDAO labTableDAO;
    private LaboratoryDAO laboratoryDAO;
    private final List<Integer> createdTableIds = new ArrayList<>();
    private final List<Integer> createdLabIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        labTableDAO = new LabTableDAO();
        laboratoryDAO = new LaboratoryDAO();
    }

    @AfterEach
    void tearDown() throws SQLException {
        for (int tableId : createdTableIds) {
            labTableDAO.deleteLabTable(tableId);
        }

        for (int labId : createdLabIds) {
            laboratoryDAO.deleteLaboratory(labId);
        }
    }

    @Test
    void shouldAddLabTableAndReturnGeneratedId() throws SQLException {
        int labId = addTestLaboratory();
        LabTable labTable = createLabTable(labId);

        int tableId = labTableDAO.addLabTable(labTable);
        createdTableIds.add(tableId);

        assertTrue(tableId > 0);

        LabTable savedTable = labTableDAO.getLabTableById(tableId);

        assertNotNull(savedTable);
        assertEquals(labTable.getTableNumber(), savedTable.getTableNumber());
        assertEquals(labId, savedTable.getLabId());
    }

    @Test
    void shouldReturnLabTableById() throws SQLException {
        int labId = addTestLaboratory();
        int tableId = addTestLabTable(labId);

        LabTable result = labTableDAO.getLabTableById(tableId);

        assertNotNull(result);
        assertEquals(tableId, result.getTableId());
    }

    @Test
    void shouldReturnLabTablesByLabId() throws SQLException {
        int firstLabId = addTestLaboratory();
        int secondLabId = addTestLaboratory();

        int firstTableId = addTestLabTable(firstLabId);
        int secondTableId = addTestLabTable(firstLabId);
        addTestLabTable(secondLabId);

        List<LabTable> results =
                labTableDAO.getLabTablesByLabId(firstLabId);

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(
                table -> table.getTableId() == firstTableId
        ));
        assertTrue(results.stream().anyMatch(
                table -> table.getTableId() == secondTableId
        ));
    }

    @Test
    void shouldUpdateLabTableNumber() throws SQLException {
        int labId = addTestLaboratory();
        int tableId = addTestLabTable(labId);

        String updatedNumber = "Updated-" + uniqueSuffix();

        LabTable updatedTable = new LabTable(
                tableId,
                updatedNumber,
                labId
        );

        boolean updated = labTableDAO.updateLabTable(updatedTable);

        assertTrue(updated);

        LabTable result = labTableDAO.getLabTableById(tableId);

        assertNotNull(result);
        assertEquals(updatedNumber, result.getTableNumber());
    }

    @Test
    void shouldDeleteLabTable() throws SQLException {
        int labId = addTestLaboratory();
        int tableId = addTestLabTable(labId);

        boolean deleted = labTableDAO.deleteLabTable(tableId);

        assertTrue(deleted);
        assertNull(labTableDAO.getLabTableById(tableId));

        createdTableIds.remove(Integer.valueOf(tableId));
    }

    @Test
    void shouldReturnFalseWhenDeletingNonexistentLabTable() throws SQLException {
        boolean deleted = labTableDAO.deleteLabTable(-1);

        assertFalse(deleted);
    }

    private int addTestLaboratory() throws SQLException {
        String unique = uniqueSuffix();

        Laboratory laboratory = new Laboratory(
                "LabTable Test " + unique,
                "R" + unique
        );

        int labId = laboratoryDAO.addLaboratory(laboratory);
        createdLabIds.add(labId);

        return labId;
    }

    private int addTestLabTable(int labId) throws SQLException {
        int tableId = labTableDAO.addLabTable(createLabTable(labId));
        createdTableIds.add(tableId);
        return tableId;
    }

    private LabTable createLabTable(int labId) {
        return new LabTable(
                "Table-" + uniqueSuffix(),
                labId
        );
    }

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}