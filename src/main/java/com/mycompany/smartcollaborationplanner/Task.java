
package com.mycompany.smartcollaborationplanner;

public class Task {
    private String type;
    private String assignedTo;
    private String status;
    private String startTime;
    private String duration;

    public Task(String type, String assignedTo) {
        this.type = type;
        this.assignedTo = assignedTo;
        this.status = "Pending";
        this.startTime = "--:--:--";
        this.duration = "00:00:00";
    }
    public String getType() { return type; }
    public String getAssignedTo() { return assignedTo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getDuration() { return duration; }
    public void setDuration(String duration) { this.duration = duration; }
}