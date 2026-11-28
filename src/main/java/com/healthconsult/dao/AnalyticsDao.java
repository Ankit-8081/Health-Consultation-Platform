package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.ActivityEntry;
import com.healthconsult.model.ProfessionalStat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** Read-only aggregate queries for the admin analytics page. */
public interface AnalyticsDao {

    /** Keys are Role names. Roles with no users may be missing. */
    Map<String, Integer> countUsersByRole() throws AppException;

    /** Keys are AppointmentStatus names. Statuses with no rows may be missing. */
    Map<String, Integer> countAppointmentsByStatus() throws AppException;

    /** Appointments created (booked) per calendar day, from..to inclusive. Days with none may be missing. */
    Map<LocalDate, Integer> countBookingsPerDay(LocalDate from, LocalDate to) throws AppException;

    /** Professionals ordered by completed appointments, highest first. */
    List<ProfessionalStat> topProfessionalsByCompleted(int limit) throws AppException;

    int countActivity(String action, LocalDateTime since) throws AppException;

    List<ActivityEntry> latestActivity(int limit) throws AppException;
}
