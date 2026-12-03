
package edu.najah.labmanagement.model;

public class Item {

    private int itemId;
    private String name;
    private String description;
    private String unit;

    public Item() {
    }

    public Item(String name, String description, String unit) {
        this.name = name;
        this.description = description;
        this.unit = unit;
    }

    public Item(int itemId, String name, String description, String unit) {
        this.itemId = itemId;
        this.name = name;
        this.description = description;
        this.unit = unit;
    }

    public int getItemId() {
        return itemId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }
}
