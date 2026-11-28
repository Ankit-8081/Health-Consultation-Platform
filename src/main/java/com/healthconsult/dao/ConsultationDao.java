package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.Advice;
import com.healthconsult.model.Consultation;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/**
 * The {@code consultations} table. The professional side reads and writes the full row; the patient side
 * ({@link #findAdviceByPatient}) never selects {@code private_notes}.
 */
public interface ConsultationDao {

    /** The full row including private notes. For the professional only. */
    Optional<Consultation> findByAppointment(int appointmentId) throws AppException;

    /** Inserts, or updates when the appointment already has a consultation. Runs in the caller's transaction. */
    void upsert(Connection c, Consultation consultation) throws AppException;

    /** A patient's advice for their own appointments, newest first. No private notes. */
    List<Advice> findAdviceByPatient(int patientId) throws AppException;
}
