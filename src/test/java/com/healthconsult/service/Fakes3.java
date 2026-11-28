package com.healthconsult.service;

import com.healthconsult.dao.ActivityLogDao;
import com.healthconsult.dao.AdminUserDao;
import com.healthconsult.dao.AnalyticsDao;
import com.healthconsult.dao.SettingsDao;
import com.healthconsult.exception.AppException;
import com.healthconsult.model.ActivityEntry;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.NewProfessional;
import com.healthconsult.model.ProfessionalStat;
import com.healthconsult.model.Role;
import com.healthconsult.model.Settings;
import com.healthconsult.model.UserStatus;
import com.healthconsult.model.UserSummary;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** In-memory stand-ins for the admin DAOs (F4, F10, F12, F13). */
final class Fakes3 {

    private Fakes3() {
    }

    static class FakeActivityLogDao implements ActivityLogDao {
        final List<String> entries = new ArrayList<>();
        @Override public void log(Integer userId, String action, String details) {
            entries.add(userId + "|" + action + "|" + details);
        }
        boolean has(String action) { return entries.stream().anyMatch(e -> e.contains("|" + action + "|")); }
    }

    static class FakeAdminUserDao implements AdminUserDao {
        final List<UserSummary> users = new ArrayList<>();
        final List<NewProfessional> createdProfessionals = new ArrayList<>();
        private final Map<Integer, String> licenses = new HashMap<>();
        private int nextId = 100;

        UserSummary add(int id, String name, String email, Role role, UserStatus status) {
            UserSummary u = new UserSummary(id, name, email, role, status, LocalDate.of(2026, 1, 1));
            users.add(u);
            return u;
        }
        void addLicense(int id, String license) { licenses.put(id, license); }
        UserSummary byId(int id) { return findSummary(id).orElse(null); }

        @Override public List<UserSummary> search(Role role, String term) {
            List<UserSummary> out = new ArrayList<>();
            String t = term == null ? "" : term.toLowerCase(Locale.ROOT);
            for (UserSummary u : users) {
                boolean roleOk = role == null || u.getRole() == role;
                boolean termOk = t.isEmpty() || u.getFullName().toLowerCase(Locale.ROOT).contains(t)
                        || u.getEmail().toLowerCase(Locale.ROOT).contains(t);
                if (roleOk && termOk) out.add(u);
            }
            return out;
        }
        @Override public Optional<UserSummary> findSummary(int userId) {
            for (UserSummary u : users) if (u.getUserId() == userId) return Optional.of(u);
            return Optional.empty();
        }
        @Override public void updateStatus(int userId, UserStatus status) {
            for (int i = 0; i < users.size(); i++) {
                UserSummary u = users.get(i);
                if (u.getUserId() == userId) {
                    users.set(i, new UserSummary(u.getUserId(), u.getFullName(), u.getEmail(), u.getRole(), status, u.getCreatedDate()));
                }
            }
        }
        @Override public boolean emailExists(String email) {
            for (UserSummary u : users) if (u.getEmail().equalsIgnoreCase(email)) return true;
            return false;
        }
        @Override public boolean licenseExists(String licenseNo) {
            return licenses.values().stream().anyMatch(l -> l.equalsIgnoreCase(licenseNo));
        }
        @Override public int insertProfessional(Connection c, NewProfessional p) {
            int id = nextId++;
            add(id, p.getFullName(), p.getEmail(), Role.PROFESSIONAL, UserStatus.ACTIVE);
            licenses.put(id, p.getLicenseNo());
            createdProfessionals.add(p);
            return id;
        }
    }

    static class FakeSettingsDao3 implements SettingsDao {
        Settings settings = Settings.defaults();
        int saves;
        int lastAdmin = -1;
        @Override public Settings load() { return settings; }
        @Override public void save(Settings s, int adminId) { settings = s; saves++; lastAdmin = adminId; }
    }

    static class FakeAnalyticsDao implements AnalyticsDao {
        Map<String, Integer> users = new HashMap<>();
        Map<String, Integer> statuses = new HashMap<>();
        Map<LocalDate, Integer> perDay = new HashMap<>();
        List<ProfessionalStat> top = new ArrayList<>();
        List<ActivityEntry> latest = new ArrayList<>();
        int viewRecords;
        LocalDateTime lastSince;
        String lastAction;
        int lastTopLimit;
        int lastLatestLimit;
        LocalDate lastFrom;
        LocalDate lastTo;

        @Override public Map<String, Integer> countUsersByRole() { return users; }
        @Override public Map<String, Integer> countAppointmentsByStatus() { return statuses; }
        @Override public Map<LocalDate, Integer> countBookingsPerDay(LocalDate from, LocalDate to) {
            lastFrom = from; lastTo = to; return perDay;
        }
        @Override public List<ProfessionalStat> topProfessionalsByCompleted(int limit) { lastTopLimit = limit; return top; }
        @Override public int countActivity(String action, LocalDateTime since) { lastAction = action; lastSince = since; return viewRecords; }
        @Override public List<ActivityEntry> latestActivity(int limit) { lastLatestLimit = limit; return latest; }
    }

    /** Fakes.FakeAppointmentDao plus the joined list the admin page needs. */
    static class FakeAppointmentDao3 extends Fakes.FakeAppointmentDao {
        @Override public List<Appointment> findAllDetailed() throws AppException { return findAll(); }
    }
}
