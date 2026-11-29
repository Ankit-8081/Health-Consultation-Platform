package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.model.DashboardData;
import com.healthconsult.model.HealthRecord;
import com.healthconsult.model.ProfessionalSummary;
import com.healthconsult.model.RecordType;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DashboardServiceTest {

    private static final LocalDate TODAY = Fakes2.TODAY;

    private Fakes.FakeAppointmentDao patientAppts;
    private Fakes2.FakeProAppointmentDao proAppts;
    private Fakes2.FakeConsultationDao consultations;
    private Fakes2.FakeHealthRecordDao records;
    private Fakes.FakeProfessionalDao professionals;
    private Fakes3.FakeAnalyticsDao analytics;
    private DashboardService service;

    @BeforeEach
    void setUp() {
        patientAppts = new Fakes.FakeAppointmentDao();
        proAppts = new Fakes2.FakeProAppointmentDao();
        consultations = new Fakes2.FakeConsultationDao(proAppts);
        records = new Fakes2.FakeHealthRecordDao();
        professionals = new Fakes.FakeProfessionalDao();
        analytics = new Fakes3.FakeAnalyticsDao();
        service = new DashboardService(patientAppts, proAppts, consultations, records, professionals, analytics, Fakes2.clock());
    }

    private static int n(DashboardData d, String key) { return d.getCounts().get(key); }

    private static Appointment appt(int id, int patient, int pro, LocalDate d, int hour, AppointmentStatus s) {
        return new Appointment(id, patient, pro, d, LocalTime.of(hour, 0), LocalTime.of(hour, 30), s, "checkup");
    }

    @Test
    void patientCountsOnlyFutureBookedAppointments() throws Exception {
        patientAppts.rows.add(appt(1, 5, 2, TODAY, 9, AppointmentStatus.BOOKED));        // earlier today: past
        patientAppts.rows.add(appt(2, 5, 2, TODAY, 15, AppointmentStatus.BOOKED));       // later today
        patientAppts.rows.add(appt(3, 5, 2, TODAY.plusDays(2), 9, AppointmentStatus.BOOKED));
        patientAppts.rows.add(appt(4, 5, 2, TODAY.plusDays(3), 9, AppointmentStatus.CANCELLED));
        patientAppts.rows.add(appt(5, 6, 2, TODAY.plusDays(1), 9, AppointmentStatus.BOOKED)); // someone else
        DashboardData d = service.forPatient(5);
        assertEquals(2, n(d, "upcoming"));
        assertEquals(2, d.getAppointments().size());
        assertEquals(2, d.getAppointments().get(0).getAppointmentId());   // soonest first
    }

    @Test
    void patientListIsLimitedToFive() throws Exception {
        for (int i = 1; i <= 8; i++) patientAppts.rows.add(appt(i, 5, 2, TODAY.plusDays(i), 9, AppointmentStatus.BOOKED));
        DashboardData d = service.forPatient(5);
        assertEquals(8, n(d, "upcoming"));
        assertEquals(5, d.getAppointments().size());
    }

    @Test
    void patientAdviceAndRecordCountsAreForThatPatientOnly() throws Exception {
        records.rows.add(new HealthRecord(1, 5, RecordType.ALLERGY, "Peanuts", null, TODAY.minusDays(3)));
        records.rows.add(new HealthRecord(2, 5, RecordType.CONDITION, "Asthma", null, TODAY.minusDays(9)));
        records.rows.add(new HealthRecord(3, 6, RecordType.OTHER, "Not mine", null, TODAY.minusDays(1)));
        DashboardData d = service.forPatient(5);
        assertEquals(2, n(d, "records"));
        assertEquals(0, n(d, "advice"));
    }

    @Test
    void patientSeesAtMostFourSpecialists() throws Exception {
        for (int i = 1; i <= 6; i++) professionals.rows.add(new ProfessionalSummary(i, "Dr. " + i, "General"));
        assertEquals(4, service.forPatient(5).getProfessionals().size());
    }

    @Test
    void professionalQueueHoldsTodayWithoutCancelledSortedByTime() throws Exception {
        proAppts.rows.add(appt(1, 5, 2, TODAY, 14, AppointmentStatus.BOOKED));
        proAppts.rows.add(appt(2, 6, 2, TODAY, 11, AppointmentStatus.BOOKED));
        proAppts.rows.add(appt(3, 7, 2, TODAY, 12, AppointmentStatus.CANCELLED));
        proAppts.rows.add(appt(4, 8, 2, TODAY.plusDays(1), 9, AppointmentStatus.BOOKED));
        proAppts.rows.add(appt(5, 9, 2, TODAY.minusDays(1), 9, AppointmentStatus.COMPLETED));
        DashboardData d = service.forProfessional(2);
        assertEquals(2, n(d, "today"));
        assertEquals(2, d.getAppointments().get(0).getAppointmentId());
        assertEquals(1, d.getAppointments().get(1).getAppointmentId());
        assertEquals(3, n(d, "upcoming"));     // 11:00 and 14:00 today (clock is 10:00) plus tomorrow
        assertEquals(1, n(d, "completed"));
    }

    @Test
    void adminTotalsComeFromAnalytics() throws Exception {
        analytics.users.put("PATIENT", 4);
        analytics.users.put("PROFESSIONAL", 2);
        analytics.users.put("ADMIN", 1);
        analytics.statuses.put("BOOKED", 3);
        DashboardData d = service.forAdmin();
        assertEquals(7, n(d, "users"));
        assertEquals(2, n(d, "professionals"));
        assertEquals(3, n(d, "booked"));
        assertTrue(d.getActivity().isEmpty());
    }

    @Test
    void adminDashboardWorksWhenThereIsNoData() throws Exception {
        DashboardData d = service.forAdmin();
        assertEquals(0, n(d, "users"));
        assertEquals(0, n(d, "professionals"));
        assertEquals(0, n(d, "booked"));
    }

    @Test
    void dashboardsCountUnreadMessages() throws Exception {
        Fakes5.FakeMessageDao msgs = new Fakes5.FakeMessageDao();
        msgs.add(2, 5, "hi", TODAY.atTime(8, 0), null);
        msgs.add(2, 5, "read", TODAY.atTime(8, 5), TODAY.atTime(9, 0));
        msgs.add(5, 2, "reply", TODAY.atTime(9, 0), null);
        DashboardService withMessages = new DashboardService(patientAppts, proAppts, consultations, records,
                professionals, analytics, null, msgs, Fakes2.clock());
        assertEquals(1, n(withMessages.forPatient(5), "unreadMessages"));
        assertEquals(1, n(withMessages.forProfessional(2), "unreadMessages"));
        assertEquals(0, n(service.forPatient(5), "unreadMessages"));
    }
}
