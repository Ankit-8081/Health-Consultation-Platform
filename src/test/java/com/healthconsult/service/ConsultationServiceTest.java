package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.model.Consultation;
import com.healthconsult.model.HealthRecord;
import com.healthconsult.model.RecordType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsultationServiceTest {

    private static final int PRO = 10;
    private static final int OTHER_PRO = 11;
    private static final int PATIENT = 1;

    private Fakes2.FakeProAppointmentDao appts;
    private Fakes2.FakeConsultationDao consultations;
    private Fakes2.FakeHealthRecordDao records;
    private Fakes2.FakeActivityLogDao log;
    private ConsultationService service;
    private Appointment booked;

    @BeforeEach
    void setUp() {
        appts = new Fakes2.FakeProAppointmentDao();
        consultations = new Fakes2.FakeConsultationDao(appts);
        records = new Fakes2.FakeHealthRecordDao();
        log = new Fakes2.FakeActivityLogDao();
        service = new ConsultationService(appts, consultations, records, log, new Fakes.FakeTransactor(), Fakes2.clock());
        booked = appts.add(PATIENT, PRO, AppointmentStatus.BOOKED, "Asha");
    }

    @Test
    void saveStoresConsultationAndMarksAppointmentCompleted() throws Exception {
        service.save(PRO, booked.getAppointmentId(), "Rest and fluids", "Paracetamol", "looks anxious", "2026-12-01");
        assertEquals(AppointmentStatus.COMPLETED, booked.getStatus());
        Consultation k = consultations.findByAppointment(booked.getAppointmentId()).orElseThrow();
        assertEquals("Rest and fluids", k.getAdvice());
        assertEquals("looks anxious", k.getPrivateNotes());
        assertEquals(Fakes2.TODAY.plusDays(5), k.getFollowUpDate());
    }

    @Test
    void savingAgainUpdatesTheSameConsultation() throws Exception {
        service.save(PRO, booked.getAppointmentId(), "First advice", "", "", "");
        service.save(PRO, booked.getAppointmentId(), "Second advice", "", "", "");
        assertEquals(1, consultations.rows.size());
        assertEquals("Second advice", consultations.rows.get(0).getAdvice());
        assertEquals(AppointmentStatus.COMPLETED, booked.getStatus());
    }

    @Test
    void emptyOptionalFieldsAreStoredAsNull() throws Exception {
        service.save(PRO, booked.getAppointmentId(), "Drink water", "  ", "", "");
        Consultation k = consultations.rows.get(0);
        assertEquals(null, k.getPrescription());
        assertEquals(null, k.getPrivateNotes());
        assertEquals(null, k.getFollowUpDate());
    }

    @Test
    void adviceIsRequiredAndLengthChecked() {
        int id = booked.getAppointmentId();
        ValidationException e = assertThrows(ValidationException.class, () -> service.save(PRO, id, "abc", "", "", ""));
        assertTrue(e.getErrors().containsKey("advice"));
        assertThrows(ValidationException.class, () -> service.save(PRO, id, "x".repeat(2001), "", "", ""));
        assertEquals(AppointmentStatus.BOOKED, booked.getStatus());
        assertTrue(consultations.rows.isEmpty());
    }

    @Test
    void prescriptionAndNotesLimitedTo2000() {
        int id = booked.getAppointmentId();
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.save(PRO, id, "Valid advice", "p".repeat(2001), "n".repeat(2001), ""));
        assertTrue(e.getErrors().containsKey("prescription"));
        assertTrue(e.getErrors().containsKey("privateNotes"));
    }

    @Test
    void pastFollowUpDateIsRejectedButTodayIsAllowed() throws Exception {
        int id = booked.getAppointmentId();
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.save(PRO, id, "Valid advice", "", "", "2026-11-25"));
        assertTrue(e.getErrors().containsKey("followUpDate"));
        service.save(PRO, id, "Valid advice", "", "", "2026-11-26");
        assertEquals(Fakes2.TODAY, consultations.rows.get(0).getFollowUpDate());
    }

    @Test
    void malformedFollowUpDateIsRejected() {
        int id = booked.getAppointmentId();
        ValidationException e = assertThrows(ValidationException.class, () -> service.save(PRO, id, "Valid advice", "", "", "soon"));
        assertTrue(e.getErrors().containsKey("followUpDate"));
    }

    @Test
    void anotherProfessionalCannotSaveOrOpen() {
        int id = booked.getAppointmentId();
        AppException e = assertThrows(AppException.class, () -> service.save(OTHER_PRO, id, "Valid advice", "", "", ""));
        assertTrue(e.getMessage().contains("not found"));
        assertThrows(AppException.class, () -> service.openForConsultation(OTHER_PRO, id));
        assertThrows(AppException.class, () -> service.existing(OTHER_PRO, id));
        assertEquals(AppointmentStatus.BOOKED, booked.getStatus());
        assertTrue(consultations.rows.isEmpty());
    }

    @Test
    void unknownAppointmentIsNotFound() {
        AppException e = assertThrows(AppException.class, () -> service.save(PRO, 999, "Valid advice", "", "", ""));
        assertTrue(e.getMessage().contains("not found"));
    }

    @Test
    void cancelledAppointmentIsRefused() {
        Appointment cancelled = appts.add(PATIENT, PRO, AppointmentStatus.CANCELLED, "Asha");
        int id = cancelled.getAppointmentId();
        assertThrows(AppException.class, () -> service.save(PRO, id, "Valid advice", "", "", ""));
        assertThrows(AppException.class, () -> service.openForConsultation(PRO, id));
        assertEquals(AppointmentStatus.CANCELLED, cancelled.getStatus());
        assertTrue(consultations.rows.isEmpty());
    }

    @Test
    void professionalSeesOwnAppointmentsOnly() throws Exception {
        appts.add(2, OTHER_PRO, AppointmentStatus.BOOKED, "Someone");
        assertEquals(1, service.appointmentsOf(PRO).size());
    }

    @Test
    void patientRecordsAreReadAndLoggedForOwnAppointment() throws Exception {
        records.save(new HealthRecord(0, PATIENT, RecordType.ALLERGY, "Peanuts", null, Fakes2.TODAY.minusDays(30)));
        records.save(new HealthRecord(0, 2, RecordType.OTHER, "Not this patient", null, Fakes2.TODAY));
        var list = service.patientRecords(PRO, booked.getAppointmentId());
        assertEquals(1, list.size());
        assertEquals("Peanuts", list.get(0).getTitle());
        assertEquals(1, log.entries.size());
        assertTrue(log.entries.get(0).startsWith(PRO + "|VIEW_RECORDS|"));
    }

    @Test
    void patientRecordsRefusedForOtherProfessionalAndNotLogged() {
        int id = booked.getAppointmentId();
        assertThrows(AppException.class, () -> service.patientRecords(OTHER_PRO, id));
        assertFalse(!log.entries.isEmpty());
    }

    @Test
    void savingAdviceWritesAnAdviceSentAuditEntry() throws Exception {
        service.save(PRO, booked.getAppointmentId(), "Rest and fluids", "", "", "");
        assertEquals(1, log.entries.stream().filter(e -> e.contains("ADVICE_SENT")).count());
        assertTrue(log.entries.get(0).startsWith(PRO + "|ADVICE_SENT|patient " + PATIENT));
    }

    @Test
    void failedSaveDoesNotNotifyThePatient() throws Exception {
        try {
            service.save(PRO, booked.getAppointmentId(), "no", "", "", "");
        } catch (com.healthconsult.exception.ValidationException expected) {
            // too short, so nothing was saved
        }
        assertTrue(log.entries.isEmpty());
    }
}
