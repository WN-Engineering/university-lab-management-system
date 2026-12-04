
package edu.najah.labmanagement.laboratory;

import edu.najah.labmanagement.dao.LaboratoryDAO;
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

class LaboratoryDAOTest {

    private LaboratoryDAO laboratoryDAO;
    private final List<Integer> createdLabIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        laboratoryDAO = new LaboratoryDAO();
    }

    @AfterEach
    void tearDown() throws SQLException {
        for (int labId : createdLabIds) {
            laboratoryDAO.deleteLaboratory(labId);
        }
    }

    @Test
    void shouldAddLaboratoryAndReturnGeneratedId() throws SQLException {
        Laboratory laboratory = createLaboratory();

        int labId = laboratoryDAO.addLaboratory(laboratory);
        createdLabIds.add(labId);

        assertTrue(labId > 0);

        Laboratory savedLaboratory =
                laboratoryDAO.getLaboratoryById(labId);

        assertNotNull(savedLaboratory);
        assertEquals(laboratory.getName(), savedLaboratory.getName());
        assertEquals(laboratory.getRoomNumber(), savedLaboratory.getRoomNumber());
    }

    @Test
    void shouldReturnLaboratoryById() throws SQLException {
        int labId = addTestLaboratory();

        Laboratory laboratory =
                laboratoryDAO.getLaboratoryById(labId);

        assertNotNull(laboratory);
        assertEquals(labId, laboratory.getLabId());
    }

    @Test
    void shouldUpdateLaboratory() throws SQLException {
        int labId = addTestLaboratory();

        Laboratory updatedLaboratory = new Laboratory(
                labId,
                "Updated Laboratory " + UUID.randomUUID(),
                "R" + UUID.randomUUID().toString().substring(0, 8)
        );

        boolean updated =
                laboratoryDAO.updateLaboratory(updatedLaboratory);

        assertTrue(updated);

        Laboratory result =
                laboratoryDAO.getLaboratoryById(labId);

        assertNotNull(result);
        assertEquals(updatedLaboratory.getName(), result.getName());
        assertEquals(updatedLaboratory.getRoomNumber(), result.getRoomNumber());
    }

    @Test
    void shouldDeleteLaboratory() throws SQLException {
        int labId = addTestLaboratory();

        boolean deleted = laboratoryDAO.deleteLaboratory(labId);

        assertTrue(deleted);
        assertNull(laboratoryDAO.getLaboratoryById(labId));
    }

    @Test
    void shouldSearchLaboratoriesByName() throws SQLException {
        String uniqueName = "SearchTest-" + UUID.randomUUID();

        Laboratory laboratory = new Laboratory(
                uniqueName,
                "R" + UUID.randomUUID().toString().substring(0, 8)
        );

        int labId = laboratoryDAO.addLaboratory(laboratory);
        createdLabIds.add(labId);

        List<Laboratory> results =
                laboratoryDAO.searchLaboratories(uniqueName);

        assertFalse(results.isEmpty());
        assertTrue(results.stream().anyMatch(
                result -> result.getLabId() == labId
        ));
    }

    @Test
    void shouldReturnNullForNonexistentLaboratory() throws SQLException {
        Laboratory laboratory =
                laboratoryDAO.getLaboratoryById(-1);

        assertNull(laboratory);
    }

    private int addTestLaboratory() throws SQLException {
        int labId = laboratoryDAO.addLaboratory(createLaboratory());
        createdLabIds.add(labId);
        return labId;
    }

    private Laboratory createLaboratory() {
        return new Laboratory(
                "DAO Test " + UUID.randomUUID(),
                "R" + UUID.randomUUID().toString().substring(0, 8)
        );
    }
}
