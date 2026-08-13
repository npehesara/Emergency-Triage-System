package com.model;

/**
 * Data Transfer Object (DTO) holding aggregated statistics
 * for the Reports & Analytics dashboard.
 */
public class ReportsStats {
    private int totalPatients;
    private int criticalCount;
    private int urgentCount;
    private int moderateCount;
    private int lowCount;
    private int waitingCount;
    private int treatmentCount;
    private int completedCount;
    private double averageWaitingTime; // in minutes

    public ReportsStats() {
    }

    // Getters and Setters
    public int getTotalPatients() {
        return totalPatients;
    }

    public void setTotalPatients(int totalPatients) {
        this.totalPatients = totalPatients;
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

    public int getWaitingCount() {
        return waitingCount;
    }

    public void setWaitingCount(int waitingCount) {
        this.waitingCount = waitingCount;
    }

    public int getTreatmentCount() {
        return treatmentCount;
    }

    public void setTreatmentCount(int treatmentCount) {
        this.treatmentCount = treatmentCount;
    }

    public int getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(int completedCount) {
        this.completedCount = completedCount;
    }

    public double getAverageWaitingTime() {
        return averageWaitingTime;
    }

    public void setAverageWaitingTime(double averageWaitingTime) {
        this.averageWaitingTime = averageWaitingTime;
    }
}
