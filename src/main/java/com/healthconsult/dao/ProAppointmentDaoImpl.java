package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.model.Appointment;
import com.healthconsult.model.AppointmentStatus;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JDBC for the professional's side of the {@code appointments} table. All SQL uses PreparedStatement. */
public class ProAppointmentDaoImpl implements ProAppointmentDao {

    private static final Logger LOG = Logger.getLogger(ProAppointmentDaoImpl.class.getName());
    private static final String SELECT =
            "SELECT a.appointment_id, a.patient_id, a.professional_id, a.appointment_date, a.start_time, a.end_time, "
                    + "a.status, a.reason, u.full_name AS patient_name FROM appointments a "
                    + "JOIN users u ON u.user_id = a.patient_id ";

    @Override
    public List<Appointment> findByProfessional(int professionalId) throws AppException {
        String sql = SELECT + "WHERE a.professional_id = ? ORDER BY a.appointment_date DESC, a.start_time DESC";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, professionalId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Appointment> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(map(rs));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw wrap("read the appointments", e);
        }
    }

    @Override
    public Optional<Appointment> findById(int appointmentId) throws AppException {
        String sql = SELECT + "WHERE a.appointment_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw wrap("read the appointment", e);
        }
    }

    @Override
    public boolean hasAppointmentWith(int professionalId, int patientId) throws AppException {
        String sql = "SELECT 1 FROM appointments WHERE professional_id = ? AND patient_id = ? LIMIT 1";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, professionalId);
            ps.setInt(2, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("check the patient's appointments", e);
        }
    }

    @Override
    public boolean updateStatus(Connection c, int professionalId, int appointmentId, AppointmentStatus status) throws AppException {
        String sql = "UPDATE appointments SET status = ? WHERE appointment_id = ? AND professional_id = ? "
                + "AND status IN ('BOOKED', 'COMPLETED')";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, appointmentId);
            ps.setInt(3, professionalId);
            // MySQL reports matched rows only if useAffectedRows is off (default), so COMPLETED -> COMPLETED still counts
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw wrap("update the appointment", e);
        }
    }

    private static Appointment map(ResultSet rs) throws SQLException {
        Appointment a = new Appointment(rs.getInt("appointment_id"), rs.getInt("patient_id"),
                rs.getInt("professional_id"), rs.getDate("appointment_date").toLocalDate(),
                rs.getTime("start_time").toLocalTime(), rs.getTime("end_time").toLocalTime(),
                AppointmentStatus.valueOf(rs.getString("status")), rs.getString("reason"));
        a.setPatientName(rs.getString("patient_name"));
        return a;
    }

    private static DataAccessException wrap(String action, SQLException e) {
        LOG.log(Level.SEVERE, "Database error while trying to " + action, e);
        return new DataAccessException("Could not " + action + ".", e);
    }
}
