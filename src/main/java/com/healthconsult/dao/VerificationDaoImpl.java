package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.model.VerificationInfo;
import com.healthconsult.model.VerificationRecord;
import com.healthconsult.model.VerificationStatus;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JDBC for the verification page. All SQL uses PreparedStatement. */
public class VerificationDaoImpl implements VerificationDao {

    private static final Logger LOG = Logger.getLogger(VerificationDaoImpl.class.getName());
    private static final String BASE =
            "SELECT u.user_id, u.full_name, u.email, u.created_at, p.specialization, p.license_no, p.qualification, "
                    + "p.experience_years, p.verification_status, p.rejection_reason, p.verified_at, d.full_name AS decided_by_name "
                    + "FROM professional_profiles p "
                    + "JOIN users u ON u.user_id = p.professional_id "
                    + "LEFT JOIN users d ON d.user_id = p.verified_by "
                    + "WHERE u.role = 'PROFESSIONAL'";

    @Override
    public List<VerificationRecord> findPending() throws AppException {
        return query(BASE + " AND p.verification_status = 'PENDING' ORDER BY u.created_at, u.user_id", 0, "list pending professionals");
    }

    @Override
    public List<VerificationRecord> findRecentDecisions(int limit) throws AppException {
        return query(BASE + " AND p.verification_status IN ('VERIFIED', 'REJECTED') AND p.verified_at IS NOT NULL "
                + "ORDER BY p.verified_at DESC, u.user_id DESC LIMIT ?", limit, "list recent decisions");
    }

    @Override
    public int countPending() throws AppException {
        String sql = "SELECT COUNT(*) FROM professional_profiles p JOIN users u ON u.user_id = p.professional_id "
                + "WHERE u.role = 'PROFESSIONAL' AND p.verification_status = 'PENDING'";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw wrap("count pending professionals", e);
        }
    }

    @Override
    public Optional<VerificationRecord> findById(int professionalId) throws AppException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(BASE + " AND u.user_id = ?")) {
            ps.setInt(1, professionalId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw wrap("read the professional", e);
        }
    }

    @Override
    public Optional<VerificationInfo> findInfo(int professionalId) throws AppException {
        String sql = "SELECT verification_status, rejection_reason FROM professional_profiles WHERE professional_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, professionalId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new VerificationInfo(VerificationStatus.valueOf(rs.getString("verification_status")),
                        rs.getString("rejection_reason")));
            }
        } catch (SQLException e) {
            throw wrap("read the verification status", e);
        }
    }

    @Override
    public boolean updateStatus(int professionalId, VerificationStatus status, int adminId, String reason) throws AppException {
        String sql = "UPDATE professional_profiles SET verification_status = ?, verified_at = NOW(), verified_by = ?, "
                + "rejection_reason = ? WHERE professional_id = ? AND verification_status <> ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, adminId);
            if (reason == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, reason);
            }
            ps.setInt(4, professionalId);
            ps.setString(5, status.name());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("save the verification decision", e);
        }
    }

    // ---------- helpers ----------

    private static List<VerificationRecord> query(String sql, int limit, String action) throws AppException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (limit > 0) {
                ps.setInt(1, limit);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<VerificationRecord> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(map(rs));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw wrap(action, e);
        }
    }

    private static VerificationRecord map(ResultSet rs) throws SQLException {
        Timestamp decided = rs.getTimestamp("verified_at");
        return new VerificationRecord(rs.getInt("user_id"), rs.getString("full_name"), rs.getString("email"),
                rs.getString("specialization"), rs.getString("license_no"), rs.getString("qualification"),
                rs.getInt("experience_years"), rs.getTimestamp("created_at").toLocalDateTime().toLocalDate(),
                VerificationStatus.valueOf(rs.getString("verification_status")), rs.getString("rejection_reason"),
                decided == null ? null : decided.toLocalDateTime(), rs.getString("decided_by_name"));
    }

    private static DataAccessException wrap(String action, SQLException e) {
        LOG.log(Level.SEVERE, "Database error while trying to " + action, e);
        return new DataAccessException("Could not " + action + ".", e);
    }
}
