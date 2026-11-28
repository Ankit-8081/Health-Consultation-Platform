package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.model.ActivityEntry;
import com.healthconsult.model.ProfessionalStat;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JDBC for the analytics page. All SQL uses PreparedStatement. */
public class AnalyticsDaoImpl implements AnalyticsDao {

    private static final Logger LOG = Logger.getLogger(AnalyticsDaoImpl.class.getName());

    @Override
    public Map<String, Integer> countUsersByRole() throws AppException {
        return groupCount("SELECT role, COUNT(*) FROM users GROUP BY role", "count users");
    }

    @Override
    public Map<String, Integer> countAppointmentsByStatus() throws AppException {
        return groupCount("SELECT status, COUNT(*) FROM appointments GROUP BY status", "count appointments");
    }

    @Override
    public Map<LocalDate, Integer> countBookingsPerDay(LocalDate from, LocalDate to) throws AppException {
        String sql = "SELECT DATE(created_at) AS day, COUNT(*) FROM appointments "
                + "WHERE created_at >= ? AND created_at < ? GROUP BY DATE(created_at)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                Map<LocalDate, Integer> out = new LinkedHashMap<>();
                while (rs.next()) {
                    Date day = rs.getDate(1);
                    out.put(day.toLocalDate(), rs.getInt(2));
                }
                return out;
            }
        } catch (SQLException e) {
            throw wrap("count the bookings per day", e);
        }
    }

    @Override
    public List<ProfessionalStat> topProfessionalsByCompleted(int limit) throws AppException {
        String sql = "SELECT u.full_name, COUNT(*) AS done FROM appointments a "
                + "JOIN users u ON u.user_id = a.professional_id WHERE a.status = 'COMPLETED' "
                + "GROUP BY a.professional_id, u.full_name ORDER BY done DESC, u.full_name LIMIT ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<ProfessionalStat> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new ProfessionalStat(rs.getString(1), rs.getInt(2)));
                }
                return out;
            }
        } catch (SQLException e) {
            throw wrap("read the top professionals", e);
        }
    }

    @Override
    public int countActivity(String action, LocalDateTime since) throws AppException {
        String sql = "SELECT COUNT(*) FROM activity_log WHERE action = ? AND created_at >= ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, action);
            ps.setTimestamp(2, Timestamp.valueOf(since));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("count the activity", e);
        }
    }

    @Override
    public List<ActivityEntry> latestActivity(int limit) throws AppException {
        String sql = "SELECT l.log_id, u.full_name, l.action, l.details, l.created_at FROM activity_log l "
                + "LEFT JOIN users u ON u.user_id = l.user_id ORDER BY l.created_at DESC, l.log_id DESC LIMIT ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<ActivityEntry> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new ActivityEntry(rs.getLong(1), rs.getString(2), rs.getString(3), rs.getString(4),
                            rs.getTimestamp(5).toLocalDateTime()));
                }
                return out;
            }
        } catch (SQLException e) {
            throw wrap("read the activity log", e);
        }
    }

    private static Map<String, Integer> groupCount(String sql, String action) throws AppException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            Map<String, Integer> out = new LinkedHashMap<>();
            while (rs.next()) {
                out.put(rs.getString(1), rs.getInt(2));
            }
            return out;
        } catch (SQLException e) {
            throw wrap(action, e);
        }
    }

    private static DataAccessException wrap(String action, SQLException e) {
        LOG.log(Level.SEVERE, "Database error while trying to " + action, e);
        return new DataAccessException("Could not " + action + ".", e);
    }
}
