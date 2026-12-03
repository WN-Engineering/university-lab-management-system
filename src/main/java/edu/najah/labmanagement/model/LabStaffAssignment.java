
package edu.najah.labmanagement.model;

public class LabStaffAssignment {

    private int assignmentId;
    private int userId;
    private int labId;

    public LabStaffAssignment() {
    }

    public LabStaffAssignment(int userId, int labId) {
        this.userId = userId;
        this.labId = labId;
    }

    public LabStaffAssignment(int assignmentId, int userId, int labId) {
        this.assignmentId = assignmentId;
        this.userId = userId;
        this.labId = labId;
    }

    public int getAssignmentId() {
        return assignmentId;
    }

    public int getUserId() {
        return userId;
    }

    public int getLabId() {
        return labId;
    }
}
