package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.model.Gender;
import com.healthconsult.model.PatientProfile;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JDBC for patient profiles. All SQL uses PreparedStatement. */
public class PatientProfileDaoImpl implements PatientProfileDao {

    private static final Logger LOG = Logger.getLogger(PatientProfileDaoImpl.class.getName());

    @Override
    public Optional<PatientProfile> findById(int patientId) throws AppException {
        String sql = "SELECT u.user_id, u.full_name, u.email, u.phone, p.date_of_birth, p.gender, p.blood_group, "
                + "p.address, p.emergency_contact FROM users u JOIN patient_profiles p ON p.patient_id = u.user_id "
                + "WHERE u.user_id = ? AND u.role = 'PATIENT'";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Date dob = rs.getDate("date_of_birth");
                String gender = rs.getString("gender");
                return Optional.of(new PatientProfile(rs.getInt("user_id"), rs.getString("full_name"),
                        rs.getString("email"), rs.getString("phone"), dob == null ? null : dob.toLocalDate(),
                        gender == null ? null : Gender.valueOf(gender), rs.getString("blood_group"),
                        rs.getString("address"), rs.getString("emergency_contact")));
            }
        } catch (SQLException e) {
            throw wrap("read the profile", e);
        }
    }

    @Override
    public void update(Connection c, PatientProfile p) throws AppException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE users SET full_name = ?, phone = ? WHERE user_id = ?")) {
            ps.setString(1, p.getFullName());
            ps.setString(2, p.getPhone());
            ps.setInt(3, p.getUserId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("update the account", e);
        }
        String sql = "UPDATE patient_profiles SET date_of_birth = ?, gender = ?, blood_group = ?, address = ?, "
                + "emergency_contact = ? WHERE patient_id = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, p.getDateOfBirth() == null ? null : Date.valueOf(p.getDateOfBirth()));
            if (p.getGender() == null) {
                ps.setNull(2, Types.VARCHAR);
            } else {
                ps.setString(2, p.getGender().name());
            }
            ps.setString(3, p.getBloodGroup());
            ps.setString(4, p.getAddress());
            ps.setString(5, p.getEmergencyContact());
            ps.setInt(6, p.getUserId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("update the profile", e);
        }
    }

    private static DataAccessException wrap(String action, SQLException e) {
        LOG.log(Level.SEVERE, "Database error while trying to " + action, e);
        return new DataAccessException("Could not " + action + ".", e);
    }
}
