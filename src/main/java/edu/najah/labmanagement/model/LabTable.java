
package edu.najah.labmanagement.model;

public class LabTable {

    private int tableId;
    private String tableNumber;
    private int labId;

    public LabTable() {
    }

    public LabTable(String tableNumber, int labId) {
        this.tableNumber = tableNumber;
        this.labId = labId;
    }

    public LabTable(int tableId, String tableNumber, int labId) {
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.labId = labId;
    }

    public int getTableId() {
        return tableId;
    }


    public String getTableNumber() {
        return tableNumber;
    }

    public void setTableNumber(String tableNumber) {
        this.tableNumber = tableNumber;
    }

    public int getLabId() {
        return labId;
    }

    public void setLabId(int labId) {
        this.labId = labId;
    }
}
