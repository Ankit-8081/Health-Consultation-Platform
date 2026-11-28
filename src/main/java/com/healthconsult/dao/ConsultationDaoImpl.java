package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.model.Advice;
import com.healthconsult.model.Consultation;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JDBC for the {@code consultations} table. All SQL uses PreparedStatement. */
public class ConsultationDaoImpl implements ConsultationDao {

    private static final Logger LOG = Logger.getLogger(ConsultationDaoImpl.class.getName());

    @Override
    public Optional<Consultation> findByAppointment(int appointmentId) throws AppException {
        String sql = "SELECT consultation_id, appointment_id, advice, prescription, private_notes, follow_up_date "
                + "FROM consultations WHERE appointment_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                Date followUp = rs.getDate("follow_up_date");
                return Optional.of(new Consultation(rs.getInt("consultation_id"), rs.getInt("appointment_id"),
                        rs.getString("advice"), rs.getString("prescription"), rs.getString("private_notes"),
                        followUp == null ? null : followUp.toLocalDate()));
            }
        } catch (SQLException e) {
            throw wrap("read the consultation", e);
        }
    }

    @Override
    public void upsert(Connection c, Consultation k) throws AppException {
        // uq_cons_appt makes appointment_id unique, so a second save updates the same row
        String sql = "INSERT INTO consultations (appointment_id, advice, prescription, private_notes, follow_up_date) "
                + "VALUES (?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE advice = VALUES(advice), "
                + "prescription = VALUES(prescription), private_notes = VALUES(private_notes), "
                + "follow_up_date = VALUES(follow_up_date)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, k.getAppointmentId());
            ps.setString(2, k.getAdvice());
            ps.setString(3, k.getPrescription());
            ps.setString(4, k.getPrivateNotes());
            ps.setDate(5, k.getFollowUpDate() == null ? null : Date.valueOf(k.getFollowUpDate()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("save the consultation", e);
        }
    }

    @Override
    public List<Advice> findAdviceByPatient(int patientId) throws AppException {
        // private_notes is deliberately not in this column list
        String sql = "SELECT a.appointment_id, a.appointment_date, u.full_name AS professional_name, "
                + "k.advice, k.prescription, k.follow_up_date "
                + "FROM consultations k JOIN appointments a ON a.appointment_id = k.appointment_id "
                + "JOIN users u ON u.user_id = a.professional_id "
                + "WHERE a.patient_id = ? AND a.status = 'COMPLETED' "
                + "ORDER BY a.appointment_date DESC, a.start_time DESC";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Advice> rows = new ArrayList<>();
                while (rs.next()) {
                    Date followUp = rs.getDate("follow_up_date");
                    LocalDate follow = followUp == null ? null : followUp.toLocalDate();
                    rows.add(new Advice(rs.getInt("appointment_id"), rs.getDate("appointment_date").toLocalDate(),
                            rs.getString("professional_name"), rs.getString("advice"), rs.getString("prescription"), follow));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw wrap("read the advice", e);
        }
    }

    private static DataAccessException wrap(String action, SQLException e) {
        LOG.log(Level.SEVERE, "Database error while trying to " + action, e);
        return new DataAccessException("Could not " + action + ".", e);
    }
}
