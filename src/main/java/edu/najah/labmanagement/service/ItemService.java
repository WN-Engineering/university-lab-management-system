
package edu.najah.labmanagement.service;

import edu.najah.labmanagement.dao.ItemDAO;
import edu.najah.labmanagement.model.Item;
import java.sql.SQLException;
import java.util.List;

public class ItemService {

    private final ItemDAO itemDAO;
    private final AuthorizationService authorizationService;

    public ItemService() {
        this.itemDAO = new ItemDAO();
        this.authorizationService = new AuthorizationService();
    }

    public int addItem(String name, String description, String unit)
            throws SQLException {

        authorizationService.requireAdmin();
        validateItemData(name, unit);

        Item item = new Item(
                name.trim(),
                description == null || description.trim().isEmpty()
                        ? null
                        : description.trim(),
                unit.trim()
        );

        return itemDAO.addItem(item);
    }

    public Item getItemById(int itemId) throws SQLException {

        authorizationService.requireAuthenticatedUser();
        validateId(itemId);

        Item item = itemDAO.getItemById(itemId);

        if (item == null) {
            throw new IllegalArgumentException("Item not found.");
        }

        return item;
    }

    public List<Item> getAllItems() throws SQLException {

        authorizationService.requireAuthenticatedUser();

        return itemDAO.getAllItems();
    }

    public List<Item> searchItems(String keyword) throws SQLException {

        authorizationService.requireAuthenticatedUser();

        if (keyword == null || keyword.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Search keyword cannot be empty."
            );
        }

        return itemDAO.searchItems(keyword.trim());
    }

    public boolean updateItem(
            int itemId,
            String name,
            String description,
            String unit
    ) throws SQLException {

        authorizationService.requireAdmin();
        validateId(itemId);
        validateItemData(name, unit);

        Item existingItem = itemDAO.getItemById(itemId);

        if (existingItem == null) {
            throw new IllegalArgumentException("Item not found.");
        }

        Item updatedItem = new Item(
                itemId,
                name.trim(),
                description == null || description.trim().isEmpty()
                        ? null
                        : description.trim(),
                unit.trim()
        );

        if (!itemDAO.updateItem(updatedItem)) {
            throw new IllegalArgumentException("Item not found.");
        }

        return true;
    }

    public boolean deleteItem(int itemId) throws SQLException {

        authorizationService.requireAdmin();
        validateId(itemId);

        if (!itemDAO.deleteItem(itemId)) {
            throw new IllegalArgumentException("Item not found.");
        }

        return true;
    }

    private void validateItemData(String name, String unit) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Item name is required.");
        }

        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("Item unit is required.");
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
