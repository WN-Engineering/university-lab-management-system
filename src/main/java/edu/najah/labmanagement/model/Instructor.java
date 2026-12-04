
package edu.najah.labmanagement.model;

public class Instructor {

    private int instructorId;
    private String name;

    public Instructor() {
    }

    public Instructor(String name) {
        this.name = name;
    }

    public Instructor(int instructorId, String name) {
        this.instructorId = instructorId;
        this.name = name;
    }

    public int getInstructorId() {
        return instructorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
