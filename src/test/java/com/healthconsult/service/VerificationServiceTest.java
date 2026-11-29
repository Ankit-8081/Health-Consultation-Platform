package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.DashboardData;
import com.healthconsult.model.NewProfessional;
import com.healthconsult.model.ProfessionalSummary;
import com.healthconsult.model.VerificationInfo;
import com.healthconsult.model.VerificationRecord;
import com.healthconsult.model.VerificationStatus;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VerificationServiceTest {

    private static final int ADMIN = 1;

    private Fakes4.FakeVerificationDao dao;
    private Fakes3.FakeActivityLogDao log;
    private VerificationService service;

    @BeforeEach
    void setUp() {
        dao = new Fakes4.FakeVerificationDao();
        log = new Fakes3.FakeActivityLogDao();
        service = new VerificationService(dao, log);
        dao.add(10, "Asha Verma", VerificationStatus.PENDING);
        dao.add(11, "Rohan Mehta", VerificationStatus.PENDING);
        dao.add(12, "Neha Rao", VerificationStatus.VERIFIED);
        dao.add(13, "Kiran Shah", VerificationStatus.REJECTED, "License not found");
    }

    @Test
    void newAdminCreatedProfessionalsStartPending() {
        NewProfessional p = new NewProfessional("Dr X", "x@example.com", null, "hash", "ENT", "LIC-1", null, 3);
        assertEquals(VerificationStatus.PENDING, p.getVerificationStatus());
    }

    @Test
    void pendingListHoldsOnlyPendingOldestFirst() throws Exception {
        List<VerificationRecord> pending = service.pending();
        assertEquals(List.of(10, 11), pending.stream().map(VerificationRecord::getProfessionalId).toList());
        assertEquals(2, service.pendingCount());
    }

    @Test
    void recentDecisionsExcludePendingAndAreNewestFirst() throws Exception {
        List<VerificationRecord> d = service.recentDecisions();
        assertEquals(List.of(13, 12), d.stream().map(VerificationRecord::getProfessionalId).toList());
    }

    @Test
    void approveVerifiesAndWritesTheActivityLog() throws Exception {
        service.approve(ADMIN, 10);
        assertEquals(VerificationStatus.VERIFIED, dao.statusOf(10));
        assertTrue(log.has("VERIFY_DOCTOR"));
        assertTrue(log.entries.get(0).startsWith("1|VERIFY_DOCTOR|professionalId=10"));
        assertEquals(1, service.pendingCount());
    }

    @Test
    void approvingARejectedProfessionalClearsTheReason() throws Exception {
        service.approve(ADMIN, 13);
        assertEquals(VerificationStatus.VERIFIED, dao.statusOf(13));
        assertNull(dao.reasonOf(13));
    }

    @Test
    void approvingAnAlreadyVerifiedProfessionalIsRefused() {
        assertThrows(AppException.class, () -> service.approve(ADMIN, 12));
        assertEquals(0, dao.updates);
        assertTrue(log.entries.isEmpty());
    }

    @Test
    void rejectStoresTheTrimmedReasonAndLogsIt() throws Exception {
        service.reject(ADMIN, 11, "  Qualification cannot be confirmed  ");
        assertEquals(VerificationStatus.REJECTED, dao.statusOf(11));
        assertEquals("Qualification cannot be confirmed", dao.reasonOf(11));
        assertTrue(log.has("REJECT_DOCTOR"));
        assertTrue(log.entries.get(0).contains("Qualification cannot be confirmed"));
    }

    @Test
    void rejectRequiresAReasonOfFiveToTwoFiftyFiveCharacters() {
        for (String bad : new String[]{null, "", "   ", "abcd", "x".repeat(256)}) {
            ValidationException e = assertThrows(ValidationException.class, () -> service.reject(ADMIN, 10, bad));
            assertTrue(e.getErrors().containsKey("reason"));
        }
        assertEquals(VerificationStatus.PENDING, dao.statusOf(10));
        assertTrue(log.entries.isEmpty());
    }

    @Test
    void rejectAcceptsExactlyTwoFiftyFiveCharacters() throws Exception {
        service.reject(ADMIN, 10, "x".repeat(255));
        assertEquals(255, dao.reasonOf(10).length());
    }

    @Test
    void rejectingAnAlreadyRejectedProfessionalIsRefused() {
        assertThrows(AppException.class, () -> service.reject(ADMIN, 13, "Still not valid"));
        assertEquals(0, dao.updates);
        assertTrue(log.entries.isEmpty());
    }

    @Test
    void aVerifiedProfessionalCanBeRejectedLater() throws Exception {
        service.reject(ADMIN, 12, "License was revoked");
        assertEquals(VerificationStatus.REJECTED, dao.statusOf(12));
    }

    @Test
    void unknownProfessionalIsRefused() {
        assertThrows(AppException.class, () -> service.approve(ADMIN, 999));
        assertThrows(AppException.class, () -> service.reject(ADMIN, 999, "No such doctor"));
        assertTrue(log.entries.isEmpty());
    }

    @Test
    void aFailedUpdateWritesNoActivityLog() {
        dao.failUpdate = true;
        assertThrows(AppException.class, () -> service.approve(ADMIN, 10));
        assertTrue(log.entries.isEmpty());
    }

    @Test
    void infoForShowsStatusAndReasonAndHidesTheBannerForUnknownIds() throws Exception {
        VerificationInfo rejected = service.infoFor(13);
        assertEquals(VerificationStatus.REJECTED, rejected.getStatus());
        assertEquals("License not found", rejected.getReason());
        assertEquals(VerificationStatus.PENDING, service.infoFor(10).getStatus());
        assertEquals(VerificationStatus.VERIFIED, service.infoFor(777).getStatus());
    }

    // ---------- booking is gated on verification ----------

    private BookingService bookingService(Fakes4.FakeGatedProfessionalDao pros) {
        Fakes.FakeAvailabilityDao availability = new Fakes.FakeAvailabilityDao();
        for (DayOfWeek d : DayOfWeek.values()) availability.add(2, d, "09:00", "13:00");
        Clock clock = Clock.fixed(Instant.parse("2026-10-12T02:30:00Z"), ZoneId.of("Asia/Kolkata"));
        return new BookingService(new Fakes.FakeAppointmentDao(), availability, pros, new Fakes.FakeSettingsDao(),
                new Fakes.FakeTransactor(), clock);
    }

    private Fakes4.FakeGatedProfessionalDao pros(boolean verified) {
        Fakes4.FakeGatedProfessionalDao pros = new Fakes4.FakeGatedProfessionalDao();
        pros.rows.add(new ProfessionalSummary(2, "Dr. Asha Verma", "General Physician"));
        if (!verified) pros.unverified.add(2);
        return pros;
    }

    @Test
    void bookingListHidesUnverifiedProfessionals() throws Exception {
        assertTrue(bookingService(pros(false)).professionals().isEmpty());
        assertEquals(1, bookingService(pros(true)).professionals().size());
    }

    @Test
    void bookingAnUnverifiedProfessionalIsRejected() throws Exception {
        BookingService s = bookingService(pros(false));
        ValidationException e = assertThrows(ValidationException.class, () -> s.book(4, 2, "2026-10-13|09:00", "Seasonal cold"));
        assertEquals(BookingService.NOT_VERIFIED, e.getErrors().get("professionalId"));
        assertTrue(s.upcomingSlots(2, 7).isEmpty());
    }

    @Test
    void bookingAVerifiedProfessionalWorks() throws Exception {
        assertFalse(bookingService(pros(true)).upcomingSlots(2, 7).isEmpty());
        assertEquals(2, bookingService(pros(true)).book(4, 2, "2026-10-13|09:00", "Seasonal cold").getProfessionalId());
    }

    // ---------- admin dashboard counter ----------

    @Test
    void adminDashboardShowsThePendingCount() throws Exception {
        DashboardService dash = new DashboardService(new Fakes.FakeAppointmentDao(), new Fakes2.FakeProAppointmentDao(),
                new Fakes2.FakeConsultationDao(new Fakes2.FakeProAppointmentDao()), new Fakes2.FakeHealthRecordDao(),
                new Fakes.FakeProfessionalDao(), new Fakes3.FakeAnalyticsDao(), dao, null, Fakes2.clock());
        DashboardData d = dash.forAdmin();
        assertEquals(2, (int) d.getCounts().get("pendingDoctors"));
    }
}
