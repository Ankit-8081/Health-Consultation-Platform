package com.healthconsult.service;

import com.healthconsult.dao.AnalyticsDao;
import com.healthconsult.dao.AnalyticsDaoImpl;
import com.healthconsult.dao.AppointmentDao;
import com.healthconsult.dao.AppointmentDaoImpl;
import com.healthconsult.dao.ConsultationDao;
import com.healthconsult.dao.ConsultationDaoImpl;
import com.healthconsult.dao.HealthRecordDao;
import com.healthconsult.dao.HealthRecordDaoImpl;
import com.healthconsult.dao.MessageDao;
import com.healthconsult.dao.MessageDaoImpl;
import com.healthconsult.dao.ProAppointmentDao;
import com.healthconsult.dao.ProAppointmentDaoImpl;
import com.healthconsult.dao.ProfessionalDao;
import com.healthconsult.dao.ProfessionalDaoImpl;
import com.healthconsult.dao.VerificationDao;
import com.healthconsult.dao.VerificationDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.model.DashboardData;
import com.healthconsult.model.ProfessionalSummary;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Numbers and short lists for the three dashboards, built from the existing DAOs (read only). */
public class DashboardService {

    static final int LIST_LIMIT = 5;
    static final int SPECIALISTS_SHOWN = 4;

    private final AppointmentDao appointments;
    private final ProAppointmentDao proAppointments;
    private final ConsultationDao consultations;
    private final HealthRecordDao records;
    private final ProfessionalDao professionals;
    private final AnalyticsDao analytics;
    private final VerificationDao verification;
    private final MessageDao messages;
    private final Clock clock;

    public DashboardService() {
        this(new AppointmentDaoImpl(), new ProAppointmentDaoImpl(), new ConsultationDaoImpl(),
                new HealthRecordDaoImpl(), new ProfessionalDaoImpl(), new AnalyticsDaoImpl(), new VerificationDaoImpl(),
                new MessageDaoImpl(), Clock.systemDefaultZone());
    }

    /** Without a verification DAO the admin counter "pendingDoctors" is 0. */
    DashboardService(AppointmentDao appointments, ProAppointmentDao proAppointments, ConsultationDao consultations,
                     HealthRecordDao records, ProfessionalDao professionals, AnalyticsDao analytics, Clock clock) {
        this(appointments, proAppointments, consultations, records, professionals, analytics, null, null, clock);
    }

    /** {@code verification} and {@code messages} may be null (older tests); their counters are then 0. */
    DashboardService(AppointmentDao appointments, ProAppointmentDao proAppointments, ConsultationDao consultations,
                     HealthRecordDao records, ProfessionalDao professionals, AnalyticsDao analytics,
                     VerificationDao verification, MessageDao messages, Clock clock) {
        this.appointments = appointments;
        this.proAppointments = proAppointments;
        this.consultations = consultations;
        this.records = records;
        this.professionals = professionals;
        this.analytics = analytics;
        this.verification = verification;
        this.messages = messages;
        this.clock = clock;
    }

    public DashboardData forPatient(int patientId) throws AppException {
        LocalDateTime now = LocalDateTime.now(clock);
        List<Appointment> upcoming = new ArrayList<>();
        for (Appointment a : appointments.findByPatient(patientId)) {
            if (a.getStatus() == AppointmentStatus.BOOKED && !a.startsAt().isBefore(now)) {
                upcoming.add(a);
            }
        }
        upcoming.sort(Comparator.comparing(Appointment::startsAt));

        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("upcoming", upcoming.size());
        counts.put("advice", consultations.findAdviceByPatient(patientId).size());
        counts.put("records", records.findByPatient(patientId).size());
        counts.put("unreadMessages", unread(patientId));

        List<ProfessionalSummary> all = professionals.findAllActive();
        List<ProfessionalSummary> shown = all.subList(0, Math.min(SPECIALISTS_SHOWN, all.size()));
        return new DashboardData(counts, limit(upcoming), shown, List.of());
    }

    public DashboardData forProfessional(int professionalId) throws AppException {
        LocalDateTime now = LocalDateTime.now(clock);
        LocalDate today = now.toLocalDate();
        List<Appointment> queue = new ArrayList<>();
        int upcoming = 0;
        int completed = 0;
        for (Appointment a : proAppointments.findByProfessional(professionalId)) {
            if (a.getStatus() == AppointmentStatus.COMPLETED) {
                completed++;
            }
            if (a.getStatus() == AppointmentStatus.BOOKED && !a.startsAt().isBefore(now)) {
                upcoming++;
            }
            if (a.getStatus() != AppointmentStatus.CANCELLED && a.getDate().equals(today)) {
                queue.add(a);
            }
        }
        queue.sort(Comparator.comparing(Appointment::getStartTime));

        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("today", queue.size());
        counts.put("upcoming", upcoming);
        counts.put("completed", completed);
        counts.put("unreadMessages", unread(professionalId));
        return new DashboardData(counts, queue, List.of(), List.of());
    }

    public DashboardData forAdmin() throws AppException {
        Map<String, Integer> users = analytics.countUsersByRole();
        Map<String, Integer> statuses = analytics.countAppointmentsByStatus();
        int totalUsers = 0;
        for (int n : users.values()) {
            totalUsers += n;
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("users", totalUsers);
        counts.put("professionals", users.getOrDefault("PROFESSIONAL", 0));
        counts.put("booked", statuses.getOrDefault("BOOKED", 0));
        counts.put("pendingDoctors", verification == null ? 0 : verification.countPending());
        return new DashboardData(counts, List.of(), List.of(), analytics.latestActivity(LIST_LIMIT));
    }

    private int unread(int userId) throws AppException {
        return messages == null ? 0 : messages.countUnread(userId);
    }

    private static List<Appointment> limit(List<Appointment> list) {
        return list.subList(0, Math.min(LIST_LIMIT, list.size()));
    }
}
