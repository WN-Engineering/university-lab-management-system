
package edu.najah.labmanagement.model;

public class TableRequirement {

    private int requirementId;
    private int labId;
    private int itemId;
    private int requiredQuantity;

    public TableRequirement() {
    }

    public TableRequirement(int labId, int itemId, int requiredQuantity) {
        this.labId = labId;
        this.itemId = itemId;
        this.requiredQuantity = requiredQuantity;
    }

    public TableRequirement(int requirementId, int labId, int itemId, int requiredQuantity) {
        this.requirementId = requirementId;
        this.labId = labId;
        this.itemId = itemId;
        this.requiredQuantity = requiredQuantity;
    }

    public int getRequirementId() {
        return requirementId;
    }

    public int getLabId() {
        return labId;
    }

    public int getItemId() {
        return itemId;
    }

    public int getRequiredQuantity() {
        return requiredQuantity;
    }

    public void setRequiredQuantity(int requiredQuantity) {
        this.requiredQuantity = requiredQuantity;
    }
}
