package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/** The professional's view of appointments (patient name filled in). The Connection method joins the caller's transaction. */
public interface ProAppointmentDao {

    /** A professional's appointments, newest first, with the patient's name filled in. */
    List<Appointment> findByProfessional(int professionalId) throws AppException;

    /** One appointment with the patient's name, whoever owns it. The service checks ownership. */
    Optional<Appointment> findById(int appointmentId) throws AppException;

    /** BR-8: true if this professional has (or had) any appointment with this patient. */
    boolean hasAppointmentWith(int professionalId, int patientId) throws AppException;

    /**
     * Sets the status of a BOOKED or COMPLETED appointment of this professional.
     * @return false if no such appointment exists (for example it was cancelled meanwhile)
     */
    boolean updateStatus(Connection c, int professionalId, int appointmentId, AppointmentStatus status) throws AppException;
}
