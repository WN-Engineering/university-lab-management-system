
package edu.najah.labmanagement.model;

public class Laboratory {

    private int labId;
    private String name;
    private String roomNumber;

    public Laboratory() {
    }

    public Laboratory(String name, String roomNumber) {
        this.name = name;
        this.roomNumber = roomNumber;
    }

    public Laboratory(int labId, String name, String roomNumber) {
        this.labId = labId;
        this.name = name;
        this.roomNumber = roomNumber;
    }

    public int getLabId() {
        return labId;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }
}
