package com.model;

/**
 * Model representing a Doctor in the system.
 * Maps to the 'Doctor' table in SQL Server.
 */
public class Doctor {
    private int doctorId;
    private String fullName;
    private String specialization;
    private String availability; // 'Available', 'Busy'

    public Doctor() {
    }

    public Doctor(int doctorId, String fullName, String specialization, String availability) {
        this.doctorId = doctorId;
        this.fullName = fullName;
        this.specialization = specialization;
        this.availability = availability;
    }

    // Getters and Setters
    public int getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(int doctorId) {
        this.doctorId = doctorId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    @Override
    public String toString() {
        return fullName + " (" + specialization + ")";
    }
}
