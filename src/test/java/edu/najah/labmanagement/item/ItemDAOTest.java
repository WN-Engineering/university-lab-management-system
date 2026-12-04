
package edu.najah.labmanagement.item;

import edu.najah.labmanagement.dao.ItemDAO;
import edu.najah.labmanagement.model.Item;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemDAOTest {

    private ItemDAO itemDAO;
    private final List<Integer> createdItemIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        itemDAO = new ItemDAO();
    }

    @AfterEach
    void tearDown() throws SQLException {
        for (int itemId : createdItemIds) {
            itemDAO.deleteItem(itemId);
        }
    }

    @Test
    void shouldAddItemAndReturnGeneratedId() throws SQLException {
        Item item = createItem();

        int itemId = itemDAO.addItem(item);
        createdItemIds.add(itemId);

        assertTrue(itemId > 0);

        Item savedItem = itemDAO.getItemById(itemId);

        assertNotNull(savedItem);
        assertEquals(item.getName(), savedItem.getName());
        assertEquals(item.getDescription(), savedItem.getDescription());
        assertEquals(item.getUnit(), savedItem.getUnit());
    }

    @Test
    void shouldReturnItemById() throws SQLException {
        int itemId = addTestItem();

        Item result = itemDAO.getItemById(itemId);

        assertNotNull(result);
        assertEquals(itemId, result.getItemId());
    }

    @Test
    void shouldReturnAllItems() throws SQLException {
        int firstItemId = addTestItem();
        int secondItemId = addTestItem();

        List<Item> results = itemDAO.getAllItems();

        assertTrue(results.stream().anyMatch(
                item -> item.getItemId() == firstItemId
        ));
        assertTrue(results.stream().anyMatch(
                item -> item.getItemId() == secondItemId
        ));
    }

    @Test
    void shouldUpdateItem() throws SQLException {
        int itemId = addTestItem();

        Item updatedItem = new Item(
                itemId,
                "Updated " + UUID.randomUUID(),
                "Updated description",
                "box"
        );

        boolean updated = itemDAO.updateItem(updatedItem);

        assertTrue(updated);

        Item result = itemDAO.getItemById(itemId);

        assertNotNull(result);
        assertEquals(updatedItem.getName(), result.getName());
        assertEquals(updatedItem.getDescription(), result.getDescription());
        assertEquals(updatedItem.getUnit(), result.getUnit());
    }

    @Test
    void shouldSearchItemsByNameOrDescription() throws SQLException {
        String uniqueKeyword = "Search-" + UUID.randomUUID();

        Item item = new Item(
                "Material " + UUID.randomUUID(),
                "Description " + uniqueKeyword,
                "piece"
        );

        int itemId = itemDAO.addItem(item);
        createdItemIds.add(itemId);

        List<Item> results = itemDAO.searchItems(uniqueKeyword);

        assertTrue(results.stream().anyMatch(
                result -> result.getItemId() == itemId
        ));
    }

    @Test
    void shouldDeleteItem() throws SQLException {
        int itemId = addTestItem();

        boolean deleted = itemDAO.deleteItem(itemId);

        assertTrue(deleted);
        assertNull(itemDAO.getItemById(itemId));

        createdItemIds.remove(Integer.valueOf(itemId));
    }

    private int addTestItem() throws SQLException {
        int itemId = itemDAO.addItem(createItem());
        createdItemIds.add(itemId);
        return itemId;
    }

    private Item createItem() {
        return new Item(
                "Item-" + UUID.randomUUID(),
                "Test description",
                "piece"
        );
    }
}
