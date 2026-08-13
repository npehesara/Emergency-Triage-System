package com.model;

import java.sql.Timestamp;

/**
 * Model representing a Patient in the Emergency Triage System.
 * Maps to the 'Patient' table in SQL Server.
 */
public class Patient {
    private int patientId;
    private String fullName;
    private int age;
    private String gender;
    private String phone;
    private String emergencyType;
    private int heartRate;
    private int spO2;
    private int systolicBP;
    private int diastolicBP;
    private double temperature;
    private int respiratoryRate;
    private String emergencySeverity;
    private int vitalInstabilityScore;
    private int ageRiskScore;
    private int waitingTimeScore;
    private int severityScore;
    private int priorityScore;
    private String status;
    private Timestamp registeredAt;
    private Timestamp lastPriorityUpdate;
    private Timestamp completedAt;
    private int registeredBy;

    // Additional fields for treatment and reporting joins
    private String doctorName;
    private Timestamp treatmentStartTime;
    private Timestamp treatmentEndTime;
    private String treatmentNotes;

    // Constructors
    public Patient() {
    }

    // Getters and Setters
    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmergencyType() {
        return emergencyType;
    }

    public void setEmergencyType(String emergencyType) {
        this.emergencyType = emergencyType;
    }

    public int getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(int heartRate) {
        this.heartRate = heartRate;
    }

    public int getSpO2() {
        return spO2;
    }

    public void setSpO2(int spO2) {
        this.spO2 = spO2;
    }

    public int getSystolicBP() {
        return systolicBP;
    }

    public void setSystolicBP(int systolicBP) {
        this.systolicBP = systolicBP;
    }

    public int getDiastolicBP() {
        return diastolicBP;
    }

    public void setDiastolicBP(int diastolicBP) {
        this.diastolicBP = diastolicBP;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public int getRespiratoryRate() {
        return respiratoryRate;
    }

    public void setRespiratoryRate(int respiratoryRate) {
        this.respiratoryRate = respiratoryRate;
    }

    public String getEmergencySeverity() {
        return emergencySeverity;
    }

    public void setEmergencySeverity(String emergencySeverity) {
        this.emergencySeverity = emergencySeverity;
    }

    public int getVitalInstabilityScore() {
        return vitalInstabilityScore;
    }

    public void setVitalInstabilityScore(int vitalInstabilityScore) {
        this.vitalInstabilityScore = vitalInstabilityScore;
    }

    public int getAgeRiskScore() {
        return ageRiskScore;
    }

    public void setAgeRiskScore(int ageRiskScore) {
        this.ageRiskScore = ageRiskScore;
    }

    public int getWaitingTimeScore() {
        return waitingTimeScore;
    }

    public void setWaitingTimeScore(int waitingTimeScore) {
        this.waitingTimeScore = waitingTimeScore;
    }

    public int getSeverityScore() {
        return severityScore;
    }

    public void setSeverityScore(int severityScore) {
        this.severityScore = severityScore;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public void setPriorityScore(int priorityScore) {
        this.priorityScore = priorityScore;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(Timestamp registeredAt) {
        this.registeredAt = registeredAt;
    }

    public Timestamp getLastPriorityUpdate() {
        return lastPriorityUpdate;
    }

    public void setLastPriorityUpdate(Timestamp lastPriorityUpdate) {
        this.lastPriorityUpdate = lastPriorityUpdate;
    }

    public Timestamp getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Timestamp completedAt) {
        this.completedAt = completedAt;
    }

    public int getRegisteredBy() {
        return registeredBy;
    }

    public void setRegisteredBy(int registeredBy) {
        this.registeredBy = registeredBy;
    }

    public String getDoctorName() {
        return doctorName;
    }

    public void setDoctorName(String doctorName) {
        this.doctorName = doctorName;
    }

    public Timestamp getTreatmentStartTime() {
        return treatmentStartTime;
    }

    public void setTreatmentStartTime(Timestamp treatmentStartTime) {
        this.treatmentStartTime = treatmentStartTime;
    }

    public Timestamp getTreatmentEndTime() {
        return treatmentEndTime;
    }

    public void setTreatmentEndTime(Timestamp treatmentEndTime) {
        this.treatmentEndTime = treatmentEndTime;
    }

    public String getTreatmentNotes() {
        return treatmentNotes;
    }

    public void setTreatmentNotes(String treatmentNotes) {
        this.treatmentNotes = treatmentNotes;
    }

    @Override
    public String toString() {
        return "Patient{" +
                "patientId=" + patientId +
                ", fullName='" + fullName + '\'' +
                ", age=" + age +
                ", emergencySeverity='" + emergencySeverity + '\'' +
                ", priorityScore=" + priorityScore +
                ", status='" + status + '\'' +
                '}';
    }
}
