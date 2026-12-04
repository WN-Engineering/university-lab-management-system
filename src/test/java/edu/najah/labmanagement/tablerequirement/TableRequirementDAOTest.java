
package edu.najah.labmanagement.tablerequirement;

import edu.najah.labmanagement.dao.ItemDAO;
import edu.najah.labmanagement.dao.LaboratoryDAO;
import edu.najah.labmanagement.dao.TableRequirementDAO;
import edu.najah.labmanagement.model.Item;
import edu.najah.labmanagement.model.Laboratory;
import edu.najah.labmanagement.model.TableRequirement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TableRequirementDAOTest {

    private TableRequirementDAO requirementDAO;
    private LaboratoryDAO laboratoryDAO;
    private ItemDAO itemDAO;

    private final List<Integer> createdRequirementIds = new ArrayList<>();
    private final List<Integer> createdLabIds = new ArrayList<>();
    private final List<Integer> createdItemIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        requirementDAO = new TableRequirementDAO();
        laboratoryDAO = new LaboratoryDAO();
        itemDAO = new ItemDAO();
    }

    @AfterEach
    void tearDown() throws SQLException {
        for (int requirementId : createdRequirementIds) {
            requirementDAO.deleteRequirement(requirementId);
        }

        for (int labId : createdLabIds) {
            laboratoryDAO.deleteLaboratory(labId);
        }

        for (int itemId : createdItemIds) {
            itemDAO.deleteItem(itemId);
        }
    }

    @Test
    void shouldAddRequirementAndReturnGeneratedId() throws SQLException {
        int labId = addTestLaboratory();
        int itemId = addTestItem();

        int requirementId = requirementDAO.addRequirement(
                new TableRequirement(labId, itemId, 5)
        );
        createdRequirementIds.add(requirementId);

        assertTrue(requirementId > 0);

        TableRequirement result =
                requirementDAO.getRequirementById(requirementId);

        assertEquals(labId, result.getLabId());
        assertEquals(itemId, result.getItemId());
        assertEquals(5, result.getRequiredQuantity());
    }

    @Test
    void shouldReturnRequirementById() throws SQLException {
        int requirementId = addTestRequirement();

        TableRequirement result =
                requirementDAO.getRequirementById(requirementId);

        assertEquals(requirementId, result.getRequirementId());
    }

    @Test
    void shouldReturnRequirementsByLabId() throws SQLException {
        int firstLabId = addTestLaboratory();
        int secondLabId = addTestLaboratory();

        int firstItemId = addTestItem();
        int secondItemId = addTestItem();

        int firstRequirementId = addTestRequirement(firstLabId, firstItemId);
        int secondRequirementId = addTestRequirement(firstLabId, secondItemId);

        addTestRequirement(secondLabId, addTestItem());

        List<TableRequirement> results =
                requirementDAO.getRequirementsByLabId(firstLabId);

        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(
                requirement -> requirement.getRequirementId() == firstRequirementId
        ));
        assertTrue(results.stream().anyMatch(
                requirement -> requirement.getRequirementId() == secondRequirementId
        ));
    }

    @Test
    void shouldUpdateRequirement() throws SQLException {
        int requirementId = addTestRequirement();
        int newItemId = addTestItem();

        TableRequirement updatedRequirement = new TableRequirement(
                requirementId,
                getLabId(requirementId),
                newItemId,
                12
        );

        boolean updated =
                requirementDAO.updateRequirement(updatedRequirement);

        assertTrue(updated);

        TableRequirement result =
                requirementDAO.getRequirementById(requirementId);

        assertEquals(newItemId, result.getItemId());
        assertEquals(12, result.getRequiredQuantity());
    }

    @Test
    void shouldUpdateRequirementQuantity() throws SQLException {
        int requirementId = addTestRequirement();

        boolean updated =
                requirementDAO.updateRequirementQuantity(requirementId, 20);

        assertTrue(updated);

        TableRequirement result =
                requirementDAO.getRequirementById(requirementId);

        assertEquals(20, result.getRequiredQuantity());
    }

    @Test
    void shouldDeleteRequirement() throws SQLException {
        int requirementId = addTestRequirement();

        boolean deleted =
                requirementDAO.deleteRequirement(requirementId);

        assertTrue(deleted);
        assertNull(requirementDAO.getRequirementById(requirementId));

        createdRequirementIds.remove(Integer.valueOf(requirementId));
    }

    private int addTestLaboratory() throws SQLException {
        int labId = laboratoryDAO.addLaboratory(
                new Laboratory(
                        "Requirement Test " + UUID.randomUUID(),
                        "R" + UUID.randomUUID().toString().substring(0, 8)
                )
        );

        createdLabIds.add(labId);
        return labId;
    }

    private int addTestItem() throws SQLException {
        int itemId = itemDAO.addItem(
                new Item(
                        "Requirement Item " + UUID.randomUUID(),
                        "Test description",
                        "piece"
                )
        );

        createdItemIds.add(itemId);
        return itemId;
    }

    private int addTestRequirement() throws SQLException {
        return addTestRequirement(addTestLaboratory(), addTestItem());
    }

    private int addTestRequirement(int labId, int itemId) throws SQLException {
        int requirementId = requirementDAO.addRequirement(
                new TableRequirement(labId, itemId, 5)
        );

        createdRequirementIds.add(requirementId);
        return requirementId;
    }

    private int getLabId(int requirementId) throws SQLException {
        return requirementDAO.getRequirementById(requirementId).getLabId();
    }
}
