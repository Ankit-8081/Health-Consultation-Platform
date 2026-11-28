package com.healthconsult.service;

import com.healthconsult.dao.ActivityLogDao;
import com.healthconsult.dao.ConsultationDao;
import com.healthconsult.dao.HealthRecordDao;
import com.healthconsult.dao.PatientProfileDao;
import com.healthconsult.dao.ProAppointmentDao;
import com.healthconsult.model.Advice;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.model.Consultation;
import com.healthconsult.model.HealthRecord;
import com.healthconsult.model.PatientProfile;
import java.sql.Connection;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

/** In-memory stand-ins for the consultation, records and profile DAOs. Use with Fakes.FakeTransactor. */
final class Fakes2 {

    static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    /** "Today" in every test of these services: 2026-11-26. */
    static final LocalDate TODAY = LocalDate.of(2026, 11, 26);

    private Fakes2() {
    }

    static Clock clock() {
        return Clock.fixed(TODAY.atTime(10, 0).atZone(ZONE).toInstant(), ZONE);
    }

    static class FakeProAppointmentDao implements ProAppointmentDao {
        final List<Appointment> rows = new ArrayList<>();
        private final AtomicInteger ids = new AtomicInteger(1);

        Appointment add(int patientId, int proId, AppointmentStatus status, String patientName) {
            Appointment a = new Appointment(ids.getAndIncrement(), patientId, proId, TODAY.minusDays(1),
                    java.time.LocalTime.of(9, 0), java.time.LocalTime.of(9, 30), status, "checkup");
            a.setPatientName(patientName);
            rows.add(a);
            return a;
        }
        @Override public List<Appointment> findByProfessional(int proId) {
            List<Appointment> out = new ArrayList<>();
            for (Appointment a : rows) if (a.getProfessionalId() == proId) out.add(a);
            return out;
        }
        @Override public Optional<Appointment> findById(int id) {
            for (Appointment a : rows) if (a.getAppointmentId() == id) return Optional.of(a);
            return Optional.empty();
        }
        @Override public boolean hasAppointmentWith(int proId, int patientId) {
            for (Appointment a : rows) if (a.getProfessionalId() == proId && a.getPatientId() == patientId) return true;
            return false;
        }
        @Override public boolean updateStatus(Connection c, int proId, int id, AppointmentStatus status) {
            for (Appointment a : rows) {
                if (a.getAppointmentId() == id && a.getProfessionalId() == proId && a.getStatus() != AppointmentStatus.CANCELLED) {
                    a.setStatus(status);
                    return true;
                }
            }
            return false;
        }
    }

    /** Stores full consultations and builds patient-side {@link Advice} the way the SQL does: without private notes. */
    static class FakeConsultationDao implements ConsultationDao {
        final List<Consultation> rows = new ArrayList<>();
        final FakeProAppointmentDao appointments;
        private final AtomicInteger ids = new AtomicInteger(1);

        FakeConsultationDao(FakeProAppointmentDao appointments) { this.appointments = appointments; }

        @Override public Optional<Consultation> findByAppointment(int appointmentId) {
            for (Consultation k : rows) if (k.getAppointmentId() == appointmentId) return Optional.of(k);
            return Optional.empty();
        }
        @Override public void upsert(Connection c, Consultation k) {
            rows.removeIf(r -> r.getAppointmentId() == k.getAppointmentId());
            k.setConsultationId(ids.getAndIncrement());
            rows.add(k);
        }
        @Override public List<Advice> findAdviceByPatient(int patientId) {
            List<Advice> out = new ArrayList<>();
            for (Consultation k : rows) {
                Appointment a = appointments.findById(k.getAppointmentId()).orElseThrow();
                if (a.getPatientId() == patientId && a.getStatus() == AppointmentStatus.COMPLETED) {
                    out.add(new Advice(a.getAppointmentId(), a.getDate(), "Dr. Test", k.getAdvice(), k.getPrescription(), k.getFollowUpDate()));
                }
            }
            out.sort((x, y) -> y.getAppointmentDate().compareTo(x.getAppointmentDate()));
            return out;
        }
    }

    static class FakeHealthRecordDao implements HealthRecordDao {
        final List<HealthRecord> rows = new ArrayList<>();
        private final AtomicInteger ids = new AtomicInteger(1);

        @Override public List<HealthRecord> findByPatient(int patientId) {
            List<HealthRecord> out = new ArrayList<>();
            for (HealthRecord r : rows) if (r.getPatientId() == patientId) out.add(r);
            return out;
        }
        @Override public Optional<HealthRecord> findById(int id) {
            for (HealthRecord r : rows) if (r.getRecordId() == id) return Optional.of(r);
            return Optional.empty();
        }
        @Override public HealthRecord save(HealthRecord r) { r.setRecordId(ids.getAndIncrement()); rows.add(r); return r; }
        @Override public void delete(int patientId, int id) {
            rows.removeIf(r -> r.getRecordId() == id && r.getPatientId() == patientId);
        }
    }

    static class FakeActivityLogDao implements ActivityLogDao {
        final List<String> entries = new ArrayList<>();
        @Override public void log(Integer userId, String action, String details) { entries.add(userId + "|" + action + "|" + details); }
    }

    static class FakePatientProfileDao implements PatientProfileDao {
        PatientProfile stored;
        int updates;
        @Override public Optional<PatientProfile> findById(int id) {
            return stored != null && stored.getUserId() == id ? Optional.of(stored) : Optional.empty();
        }
        @Override public void update(Connection c, PatientProfile p) { stored = p; updates++; }
    }
}
