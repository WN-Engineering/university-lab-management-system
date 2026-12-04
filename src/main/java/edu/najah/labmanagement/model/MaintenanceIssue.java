
package edu.najah.labmanagement.model;

import java.time.LocalDate;

public class MaintenanceIssue {

    private int issueId;
    private int tableId;
    private Integer itemId;
    private String description;
    private LocalDate reportedDate;
    private boolean resolved;
    private Integer reportedByUserId;

    public MaintenanceIssue() {
    }

    public MaintenanceIssue(int tableId, Integer itemId,
            String description, int reportedByUserId) {
        this.tableId = tableId;
        this.itemId = itemId;
        this.description = description;
        this.reportedByUserId = reportedByUserId;
    }

    public MaintenanceIssue(int issueId, int tableId, Integer itemId,
            String description, LocalDate reportedDate, boolean resolved,
            Integer reportedByUserId) {
        this.issueId = issueId;
        this.tableId = tableId;
        this.itemId = itemId;
        this.description = description;
        this.reportedDate = reportedDate;
        this.resolved = resolved;
        this.reportedByUserId = reportedByUserId;
    }

    public int getIssueId() {
        return issueId;
    }

    public int getTableId() {
        return tableId;
    }

    public Integer getItemId() {
        return itemId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getReportedDate() {
        return reportedDate;
    }

    public boolean isResolved() {
        return resolved;
    }

    public void setResolved(boolean resolved) {
        this.resolved = resolved;
    }

    public Integer getReportedByUserId() {
        return reportedByUserId;
    }
}
