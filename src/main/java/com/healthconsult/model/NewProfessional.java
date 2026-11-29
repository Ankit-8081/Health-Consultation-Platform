package com.healthconsult.model;

/** Validated data for a professional account created by an admin. Holds the password hash, never the password. */
public final class NewProfessional {

    private final String fullName;
    private final String email;
    private final String phone;
    private final String passwordHash;
    private final String specialization;
    private final String licenseNo;
    private final String qualification;
    private final int experienceYears;

    public NewProfessional(String fullName, String email, String phone, String passwordHash, String specialization,
                           String licenseNo, String qualification, int experienceYears) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.specialization = specialization;
        this.licenseNo = licenseNo;
        this.qualification = qualification;
        this.experienceYears = experienceYears;
    }

    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    /** Null when not provided. */
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }
    public String getSpecialization() { return specialization; }
    public String getLicenseNo() { return licenseNo; }
    /** Null when not provided. */
    public String getQualification() { return qualification; }
    public int getExperienceYears() { return experienceYears; }
    /** Every professional created by an admin starts PENDING and must be verified before patients can book. */
    public VerificationStatus getVerificationStatus() { return VerificationStatus.PENDING; }
}
