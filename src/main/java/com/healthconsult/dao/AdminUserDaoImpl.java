package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.NewProfessional;
import com.healthconsult.model.Role;
import com.healthconsult.model.UserStatus;
import com.healthconsult.model.UserSummary;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JDBC for the admin user pages. All SQL uses PreparedStatement. */
public class AdminUserDaoImpl implements AdminUserDao {

    private static final Logger LOG = Logger.getLogger(AdminUserDaoImpl.class.getName());
    private static final String COLUMNS = "user_id, full_name, email, role, status, created_at";
    private static final int MYSQL_DUPLICATE_ENTRY = 1062;

    @Override
    public List<UserSummary> search(Role role, String term) throws AppException {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM users WHERE 1 = 1");
        boolean hasTerm = term != null && !term.isEmpty();
        if (role != null) {
            sql.append(" AND role = ?");
        }
        if (hasTerm) {
            // LOCATE instead of LIKE, so % and _ typed by the admin are plain characters
            sql.append(" AND (LOCATE(LOWER(?), LOWER(full_name)) > 0 OR LOCATE(LOWER(?), LOWER(email)) > 0)");
        }
        sql.append(" ORDER BY created_at DESC, user_id DESC");
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql.toString())) {
            int i = 1;
            if (role != null) {
                ps.setString(i++, role.name());
            }
            if (hasTerm) {
                ps.setString(i++, term);
                ps.setString(i, term);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<UserSummary> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(map(rs));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw wrap("list users", e);
        }
    }

    @Override
    public Optional<UserSummary> findSummary(int userId) throws AppException {
        String sql = "SELECT " + COLUMNS + " FROM users WHERE user_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw wrap("read the user", e);
        }
    }

    @Override
    public void updateStatus(int userId, UserStatus status) throws AppException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET status = ? WHERE user_id = ?")) {
            ps.setString(1, status.name());
            ps.setInt(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("update the user status", e);
        }
    }

    @Override
    public boolean emailExists(String email) throws AppException {
        return exists("SELECT 1 FROM users WHERE email = ?", email, "check the email address");
    }

    @Override
    public boolean licenseExists(String licenseNo) throws AppException {
        return exists("SELECT 1 FROM professional_profiles WHERE license_no = ?", licenseNo, "check the license number");
    }

    @Override
    public int insertProfessional(Connection c, NewProfessional p) throws AppException {
        String userSql = "INSERT INTO users (full_name, email, password_hash, role, phone, status) VALUES (?, ?, ?, 'PROFESSIONAL', ?, 'ACTIVE')";
        int userId;
        try (PreparedStatement ps = c.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getFullName());
            ps.setString(2, p.getEmail());
            ps.setString(3, p.getPasswordHash());
            ps.setString(4, p.getPhone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new DataAccessException("Could not create the professional.");
                }
                userId = keys.getInt(1);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
                throw new ValidationException("email", "This email is already registered.");
            }
            throw wrap("save the user", e);
        }
        String profileSql = "INSERT INTO professional_profiles (professional_id, specialization, license_no, qualification, experience_years, "
                + "verification_status) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(profileSql)) {
            ps.setInt(1, userId);
            ps.setString(2, p.getSpecialization());
            ps.setString(3, p.getLicenseNo());
            ps.setString(4, p.getQualification());
            ps.setInt(5, p.getExperienceYears());
            ps.setString(6, p.getVerificationStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
                throw new ValidationException("licenseNo", "This license number is already registered.");
            }
            throw wrap("save the professional profile", e);
        }
        return userId;
    }

    // ---------- helpers ----------

    private static boolean exists(String sql, String value, String action) throws AppException {
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap(action, e);
        }
    }

    private static UserSummary map(ResultSet rs) throws SQLException {
        return new UserSummary(rs.getInt("user_id"), rs.getString("full_name"), rs.getString("email"),
                Role.valueOf(rs.getString("role")), UserStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime().toLocalDate());
    }

    private static DataAccessException wrap(String action, SQLException e) {
        LOG.log(Level.SEVERE, "Database error while trying to " + action, e);
        return new DataAccessException("Could not " + action + ".", e);
    }
}
