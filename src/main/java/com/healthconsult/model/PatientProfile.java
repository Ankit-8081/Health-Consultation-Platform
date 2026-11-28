package com.healthconsult.model;

import java.time.LocalDate;

/** A patient's account details joined with their profile row ({@code users} + {@code patient_profiles}). */
public class PatientProfile {

    private final int userId;
    private final String fullName;
    private final String email;
    private final String phone;
    private final LocalDate dateOfBirth;
    private final Gender gender;
    private final String bloodGroup;
    private final String address;
    private final String emergencyContact;

    public PatientProfile(int userId, String fullName, String email, String phone, LocalDate dateOfBirth,
                          Gender gender, String bloodGroup, String address, String emergencyContact) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.gender = gender;
        this.bloodGroup = bloodGroup;
        this.address = address;
        this.emergencyContact = emergencyContact;
    }

    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public Gender getGender() { return gender; }
    public String getBloodGroup() { return bloodGroup; }
    public String getAddress() { return address; }
    public String getEmergencyContact() { return emergencyContact; }
}
