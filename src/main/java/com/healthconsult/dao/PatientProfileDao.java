package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.PatientProfile;
import java.sql.Connection;
import java.util.Optional;

/** A patient's profile: the {@code users} row joined with {@code patient_profiles}. */
public interface PatientProfileDao {

    Optional<PatientProfile> findById(int patientId) throws AppException;

    /** Updates users (name, phone) and patient_profiles in the caller's transaction. Email is never changed. */
    void update(Connection c, PatientProfile profile) throws AppException;
}
