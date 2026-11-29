package com.healthconsult.service;

import com.healthconsult.dao.VerificationDao;
import com.healthconsult.exception.AppException;
import com.healthconsult.model.ProfessionalSummary;
import com.healthconsult.model.VerificationInfo;
import com.healthconsult.model.VerificationRecord;
import com.healthconsult.model.VerificationStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** In-memory stand-ins for doctor verification. */
final class Fakes4 {

    private Fakes4() {
    }

    static class FakeVerificationDao implements VerificationDao {
        static final LocalDateTime DECIDED = LocalDateTime.of(2026, 10, 1, 12, 0);
        final List<VerificationRecord> rows = new ArrayList<>();
        int updates;
        boolean failUpdate;

        VerificationRecord add(int id, String name, VerificationStatus status) {
            return add(id, name, status, null);
        }

        VerificationRecord add(int id, String name, VerificationStatus status, String reason) {
            LocalDateTime at = status == VerificationStatus.PENDING ? null : DECIDED.plusDays(id);
            VerificationRecord r = new VerificationRecord(id, name, name.toLowerCase().replace(' ', '.') + "@example.com",
                    "General Physician", "LIC-" + id, null, 5, LocalDate.of(2026, 1, id), status, reason, at, null);
            rows.add(r);
            return r;
        }

        VerificationStatus statusOf(int id) { return findById(id).orElseThrow().getStatus(); }
        String reasonOf(int id) { return findById(id).orElseThrow().getReason(); }

        @Override public List<VerificationRecord> findPending() {
            List<VerificationRecord> out = new ArrayList<>();
            for (VerificationRecord r : rows) if (r.getStatus() == VerificationStatus.PENDING) out.add(r);
            out.sort(Comparator.comparing(VerificationRecord::getRegisteredDate).thenComparingInt(VerificationRecord::getProfessionalId));
            return out;
        }
        @Override public List<VerificationRecord> findRecentDecisions(int limit) {
            List<VerificationRecord> out = new ArrayList<>();
            for (VerificationRecord r : rows) if (r.getDecidedAt() != null) out.add(r);
            out.sort(Comparator.comparing(VerificationRecord::getDecidedAt).reversed());
            return new ArrayList<>(out.subList(0, Math.min(limit, out.size())));
        }
        @Override public int countPending() { return findPending().size(); }
        @Override public Optional<VerificationRecord> findById(int id) {
            for (VerificationRecord r : rows) if (r.getProfessionalId() == id) return Optional.of(r);
            return Optional.empty();
        }
        @Override public Optional<VerificationInfo> findInfo(int id) {
            return findById(id).map(r -> new VerificationInfo(r.getStatus(), r.getReason()));
        }
        @Override public boolean updateStatus(int id, VerificationStatus status, int adminId, String reason) throws AppException {
            if (failUpdate) throw new AppException("db down");
            for (int i = 0; i < rows.size(); i++) {
                VerificationRecord r = rows.get(i);
                if (r.getProfessionalId() == id) {
                    if (r.getStatus() == status) return false;
                    rows.set(i, new VerificationRecord(id, r.getFullName(), r.getEmail(), r.getSpecialization(), r.getLicenseNo(),
                            r.getQualification(), r.getExperienceYears(), r.getRegisteredDate(), status, reason,
                            DECIDED.plusDays(100 + updates), "Admin"));
                    updates++;
                    return true;
                }
            }
            return false;
        }
    }

    /** Professional DAO that lists and accepts only professionals not in {@code unverified}. */
    static class FakeGatedProfessionalDao extends Fakes.FakeProfessionalDao {
        final Set<Integer> unverified = new HashSet<>();

        @Override public List<ProfessionalSummary> findAllActive() {
            List<ProfessionalSummary> out = new ArrayList<>();
            for (ProfessionalSummary p : rows) if (!unverified.contains(p.getId())) out.add(p);
            return out;
        }
        @Override public boolean isVerified(int id) { return !unverified.contains(id); }
    }
}
