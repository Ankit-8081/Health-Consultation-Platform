package com.healthconsult.service;

import com.healthconsult.dao.AnalyticsDao;
import com.healthconsult.dao.AnalyticsDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.model.AnalyticsReport;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.model.DayCount;
import com.healthconsult.model.Role;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** F13: builds the read-only analytics numbers. */
public class AnalyticsService {

    static final int DAYS = 7;
    static final int TOP_PROFESSIONALS = 5;
    static final int RECENT_ACTIVITY = 10;
    static final int AUDIT_DAYS = 30;
    static final String VIEW_RECORDS = "VIEW_RECORDS";

    private final AnalyticsDao dao;
    private final Clock clock;

    public AnalyticsService() {
        this(new AnalyticsDaoImpl(), Clock.system(BookingService.APP_ZONE));
    }

    public AnalyticsService(AnalyticsDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock;
    }

    public AnalyticsReport report() throws AppException {
        LocalDate today = LocalDate.now(clock);
        LocalDate first = today.minusDays(DAYS - 1);

        Map<String, Integer> users = new LinkedHashMap<>();
        Map<String, Integer> rawUsers = dao.countUsersByRole();
        for (Role r : Role.values()) {
            users.put(r.name(), rawUsers.getOrDefault(r.name(), 0));
        }
        Map<String, Integer> statuses = new LinkedHashMap<>();
        Map<String, Integer> rawStatuses = dao.countAppointmentsByStatus();
        for (AppointmentStatus s : AppointmentStatus.values()) {
            statuses.put(s.name(), rawStatuses.getOrDefault(s.name(), 0));
        }

        Map<LocalDate, Integer> perDay = dao.countBookingsPerDay(first, today);
        int busiest = 0;
        for (int i = 0; i < DAYS; i++) {
            busiest = Math.max(busiest, perDay.getOrDefault(first.plusDays(i), 0));
        }
        List<DayCount> days = new ArrayList<>();
        for (int i = 0; i < DAYS; i++) {
            LocalDate d = first.plusDays(i);
            int n = perDay.getOrDefault(d, 0);
            days.add(new DayCount(d, n, percent(n, busiest)));
        }

        return new AnalyticsReport(users, statuses, days,
                dao.topProfessionalsByCompleted(TOP_PROFESSIONALS),
                dao.countActivity(VIEW_RECORDS, today.minusDays(AUDIT_DAYS).atStartOfDay()),
                dao.latestActivity(RECENT_ACTIVITY));
    }

    /** Bar width as an integer from 0 to 100. A zero or negative maximum gives 0; a value above the maximum gives 100. */
    public static int percent(int value, int max) {
        if (max <= 0 || value <= 0) {
            return 0;
        }
        long pct = Math.round(value * 100.0 / max);
        return (int) Math.max(0, Math.min(100, pct));
    }
}
