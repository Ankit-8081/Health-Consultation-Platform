package com.healthconsult.model;

import java.util.List;
import java.util.Map;

/** What a dashboard page shows: a few named counters plus short lists. Plain getters so JSP EL can read it. */
public final class DashboardData {

    private final Map<String, Integer> counts;
    private final List<Appointment> appointments;
    private final List<ProfessionalSummary> professionals;
    private final List<ActivityEntry> activity;

    public DashboardData(Map<String, Integer> counts, List<Appointment> appointments,
                         List<ProfessionalSummary> professionals, List<ActivityEntry> activity) {
        this.counts = Map.copyOf(counts);
        this.appointments = List.copyOf(appointments);
        this.professionals = List.copyOf(professionals);
        this.activity = List.copyOf(activity);
    }

    public Map<String, Integer> getCounts() { return counts; }
    public List<Appointment> getAppointments() { return appointments; }
    public List<ProfessionalSummary> getProfessionals() { return professionals; }
    public List<ActivityEntry> getActivity() { return activity; }
}
