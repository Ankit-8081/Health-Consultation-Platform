package com.healthconsult.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Immutable snapshot of the numbers on the admin analytics page. Map keys are enum names, so EL can iterate them. */
public final class AnalyticsReport {

    private final Map<String, Integer> usersByRole;
    private final Map<String, Integer> appointmentsByStatus;
    private final List<DayCount> bookingsPerDay;
    private final List<ProfessionalStat> topProfessionals;
    private final int viewRecordsLast30Days;
    private final List<ActivityEntry> recentActivity;

    public AnalyticsReport(Map<String, Integer> usersByRole, Map<String, Integer> appointmentsByStatus,
                           List<DayCount> bookingsPerDay, List<ProfessionalStat> topProfessionals,
                           int viewRecordsLast30Days, List<ActivityEntry> recentActivity) {
        this.usersByRole = Collections.unmodifiableMap(new LinkedHashMap<>(usersByRole));
        this.appointmentsByStatus = Collections.unmodifiableMap(new LinkedHashMap<>(appointmentsByStatus));
        this.bookingsPerDay = List.copyOf(bookingsPerDay);
        this.topProfessionals = List.copyOf(topProfessionals);
        this.viewRecordsLast30Days = viewRecordsLast30Days;
        this.recentActivity = List.copyOf(recentActivity);
    }

    public Map<String, Integer> getUsersByRole() { return usersByRole; }
    public Map<String, Integer> getAppointmentsByStatus() { return appointmentsByStatus; }
    public List<DayCount> getBookingsPerDay() { return bookingsPerDay; }
    public List<ProfessionalStat> getTopProfessionals() { return topProfessionals; }
    public int getViewRecordsLast30Days() { return viewRecordsLast30Days; }
    public List<ActivityEntry> getRecentActivity() { return recentActivity; }

    public int getTotalUsers() { return usersByRole.values().stream().mapToInt(Integer::intValue).sum(); }
    public int getTotalAppointments() { return appointmentsByStatus.values().stream().mapToInt(Integer::intValue).sum(); }
}
