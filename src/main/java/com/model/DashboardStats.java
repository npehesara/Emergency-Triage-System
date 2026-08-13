package com.model;

/**
 * Data Transfer Object (DTO) wrapping clinical statistics and counts
 * for the Triage Command Center Dashboard.
 */
public class DashboardStats {
    private int totalWaiting;
    private int criticalWaiting;
    private int inTreatment;
    private int completedToday;

    // Severity Breakdown
    private int criticalCount;
    private int urgentCount;
    private int moderateCount;
    private int lowCount;

    // Live Monitoring
    private String lastPatientName;

    // Default Constructor
    public DashboardStats() {
        this.lastPatientName = "None";
    }

    // Getters and Setters
    public int getTotalWaiting() {
        return totalWaiting;
    }

    public void setTotalWaiting(int totalWaiting) {
        this.totalWaiting = totalWaiting;
    }

    public int getCriticalWaiting() {
        return criticalWaiting;
    }

    public void setCriticalWaiting(int criticalWaiting) {
        this.criticalWaiting = criticalWaiting;
    }

    public int getInTreatment() {
        return inTreatment;
    }

    public void setInTreatment(int inTreatment) {
        this.inTreatment = inTreatment;
    }

    public int getCompletedToday() {
        return completedToday;
    }

    public void setCompletedToday(int completedToday) {
        this.completedToday = completedToday;
    }

    public int getCriticalCount() {
        return criticalCount;
    }

    public void setCriticalCount(int criticalCount) {
        this.criticalCount = criticalCount;
    }

    public int getUrgentCount() {
        return urgentCount;
    }

    public void setUrgentCount(int urgentCount) {
        this.urgentCount = urgentCount;
    }

    public int getModerateCount() {
        return moderateCount;
    }

    public void setModerateCount(int moderateCount) {
        this.moderateCount = moderateCount;
    }

    public int getLowCount() {
        return lowCount;
    }

    public void setLowCount(int lowCount) {
        this.lowCount = lowCount;
    }

    public String getLastPatientName() {
        return lastPatientName;
    }

    public void setLastPatientName(String lastPatientName) {
        this.lastPatientName = lastPatientName;
    }
}
