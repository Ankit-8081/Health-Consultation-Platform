package com.healthconsult.service;

import com.healthconsult.dao.PatientProfileDao;
import com.healthconsult.dao.PatientProfileDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Gender;
import com.healthconsult.model.PatientProfile;
import com.healthconsult.util.DbTransactor;
import com.healthconsult.util.Transactor;
import com.healthconsult.util.Validator;
import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** F9: a patient views and edits their own profile. Email cannot be changed here. */
public class PatientProfileService {

    /** The blood groups the form offers. */
    public static final List<String> BLOOD_GROUPS = List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");

    private final PatientProfileDao dao;
    private final Transactor transactor;
    private final Clock clock;

    public PatientProfileService() {
        this(new PatientProfileDaoImpl(), new DbTransactor(), Clock.system(BookingService.APP_ZONE));
    }

    public PatientProfileService(PatientProfileDao dao, Transactor transactor, Clock clock) {
        this.dao = dao;
        this.transactor = transactor;
        this.clock = clock;
    }

    public PatientProfile get(int patientId) throws AppException {
        return dao.findById(patientId).orElseThrow(() -> new AppException("Profile not found."));
    }

    /**
     * Updates users and patient_profiles in one transaction and returns the saved profile.
     * Empty optional fields are stored as NULL.
     *
     * @throws ValidationException any field outside its rule
     */
    public PatientProfile update(int patientId, String fullName, String phone, String dateOfBirth, String gender,
                                 String bloodGroup, String address, String emergencyContact) throws AppException {
        PatientProfile current = get(patientId);

        Map<String, String> errors = new LinkedHashMap<>();
        String name = Validator.trim(fullName);
        if (!Validator.lengthBetween(name, 2, 100)) {
            errors.put("fullName", "Enter your name in 2 to 100 characters.");
        }
        String cleanPhone = Validator.trim(phone);
        if (!cleanPhone.isEmpty() && !Validator.isValidPhone(cleanPhone)) {
            errors.put("phone", "Enter a 10-digit phone number.");
        }
        LocalDate dob = null;
        String rawDob = Validator.trim(dateOfBirth);
        if (!rawDob.isEmpty()) {
            try {
                dob = LocalDate.parse(rawDob);
                if (!dob.isBefore(LocalDate.now(clock))) {
                    errors.put("dateOfBirth", "The date of birth must be in the past.");
                }
            } catch (DateTimeParseException e) {
                errors.put("dateOfBirth", "Enter a valid date.");
            }
        }
        Gender parsedGender = null;
        String rawGender = Validator.trim(gender);
        if (!rawGender.isEmpty()) {
            try {
                parsedGender = Gender.valueOf(rawGender);
            } catch (IllegalArgumentException e) {
                errors.put("gender", "Choose male, female or other.");
            }
        }
        String blood = Validator.trim(bloodGroup);
        if (!blood.isEmpty() && !BLOOD_GROUPS.contains(blood)) {
            errors.put("bloodGroup", "Choose a valid blood group.");
        }
        String cleanAddress = Validator.trim(address);
        if (cleanAddress.length() > 255) {
            errors.put("address", "The address can be at most 255 characters.");
        }
        String emergency = Validator.trim(emergencyContact);
        if (!emergency.isEmpty() && !Validator.isValidPhone(emergency)) {
            errors.put("emergencyContact", "Enter a 10-digit phone number.");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        PatientProfile updated = new PatientProfile(patientId, name, current.getEmail(),
                cleanPhone.isEmpty() ? null : cleanPhone, dob, parsedGender, blood.isEmpty() ? null : blood,
                cleanAddress.isEmpty() ? null : cleanAddress, emergency.isEmpty() ? null : emergency);
        transactor.run(c -> {
            dao.update(c, updated);
            return updated;
        });
        return updated;
    }
}
