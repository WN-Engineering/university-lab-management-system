
package edu.najah.labmanagement.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class LabSession {

    private int sessionId;
    private int labId;
    private int instructorId;
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;

    public LabSession() {
    }

    public LabSession(int labId, int instructorId, LocalDate sessionDate,
            LocalTime startTime, LocalTime endTime) {
        this.labId = labId;
        this.instructorId = instructorId;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public LabSession(int sessionId, int labId, int instructorId,
            LocalDate sessionDate, LocalTime startTime, LocalTime endTime) {
        this.sessionId = sessionId;
        this.labId = labId;
        this.instructorId = instructorId;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public int getSessionId() {
        return sessionId;
    }

    public int getLabId() {
        return labId;
    }

    public int getInstructorId() {
        return instructorId;
    }

    public LocalDate getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(LocalDate sessionDate) {
        this.sessionDate = sessionDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }
}
