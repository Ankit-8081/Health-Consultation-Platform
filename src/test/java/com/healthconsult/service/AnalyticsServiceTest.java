package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.model.AnalyticsReport;
import com.healthconsult.model.DayCount;
import com.healthconsult.model.ProfessionalStat;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** "Today" is fixed at 2026-10-12 (IST). */
class AnalyticsServiceTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 10, 12);

    private Fakes3.FakeAnalyticsDao dao;
    private AnalyticsService service;

    @BeforeEach
    void setUp() {
        dao = new Fakes3.FakeAnalyticsDao();
        Clock clock = Clock.fixed(Instant.parse("2026-10-12T06:00:00Z"), ZoneId.of("Asia/Kolkata"));
        service = new AnalyticsService(dao, clock);
    }

    @Test
    void percentIsClampedBetweenZeroAndHundred() {
        assertEquals(0, AnalyticsService.percent(-5, 10));
        assertEquals(0, AnalyticsService.percent(3, 0));
        assertEquals(0, AnalyticsService.percent(3, -2));
        assertEquals(100, AnalyticsService.percent(25, 10));
        assertEquals(100, AnalyticsService.percent(10, 10));
        assertEquals(50, AnalyticsService.percent(5, 10));
        assertEquals(33, AnalyticsService.percent(1, 3));
    }

    @Test
    void dayCountItselfClampsThePercent() {
        assertEquals(100, new DayCount(TODAY, 1, 500).getPercent());
        assertEquals(0, new DayCount(TODAY, 1, -40).getPercent());
    }

    @Test
    void reportCoversSevenDaysOldestFirstWithZeroFill() throws Exception {
        dao.perDay.put(TODAY, 4);
        dao.perDay.put(TODAY.minusDays(2), 2);
        AnalyticsReport r = service.report();
        assertEquals(7, r.getBookingsPerDay().size());
        assertEquals(TODAY.minusDays(6), r.getBookingsPerDay().get(0).getDate());
        assertEquals(TODAY, r.getBookingsPerDay().get(6).getDate());
        assertEquals(TODAY.minusDays(6), dao.lastFrom);
        assertEquals(TODAY, dao.lastTo);
        assertEquals(0, r.getBookingsPerDay().get(0).getCount());
        assertEquals(100, r.getBookingsPerDay().get(6).getPercent());
        assertEquals(50, r.getBookingsPerDay().get(4).getPercent());
        assertEquals(0, r.getBookingsPerDay().get(0).getPercent());
    }

    @Test
    void emptyDataGivesZeroBarsNotErrors() throws Exception {
        AnalyticsReport r = service.report();
        for (DayCount d : r.getBookingsPerDay()) {
            assertEquals(0, d.getPercent());
        }
    }

    @Test
    void everyRoleAndStatusIsPresentEvenWithoutRows() throws Exception {
        dao.users.put("PATIENT", 3);
        dao.statuses.put("BOOKED", 2);
        AnalyticsReport r = service.report();
        assertEquals(3, r.getUsersByRole().size());
        assertEquals(0, (int) r.getUsersByRole().get("ADMIN"));
        assertEquals(3, r.getTotalUsers());
        assertEquals(3, r.getAppointmentsByStatus().size());
        assertEquals(2, r.getTotalAppointments());
    }

    @Test
    void viewRecordsIsCountedFromThirtyDaysAgo() throws Exception {
        dao.viewRecords = 12;
        AnalyticsReport r = service.report();
        assertEquals(12, r.getViewRecordsLast30Days());
        assertEquals("VIEW_RECORDS", dao.lastAction);
        assertEquals(LocalDateTime.of(2026, 9, 12, 0, 0), dao.lastSince);
    }

    @Test
    void topFiveAndLatestTenAreRequested() throws Exception {
        dao.top.add(new ProfessionalStat("Dr. A", 3));
        AnalyticsReport r = service.report();
        assertEquals(5, dao.lastTopLimit);
        assertEquals(10, dao.lastLatestLimit);
        assertEquals(1, r.getTopProfessionals().size());
        assertTrue(r.getRecentActivity().isEmpty());
    }
}
