package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.model.HealthRecord;
import com.healthconsult.model.RecordType;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JDBC for the {@code health_records} table. All SQL uses PreparedStatement. */
public class HealthRecordDaoImpl implements HealthRecordDao {

    private static final Logger LOG = Logger.getLogger(HealthRecordDaoImpl.class.getName());
    private static final String COLUMNS = "record_id, patient_id, record_type, title, description, recorded_on";

    @Override
    public List<HealthRecord> findByPatient(int patientId) throws AppException {
        String sql = "SELECT " + COLUMNS + " FROM health_records WHERE patient_id = ? ORDER BY recorded_on DESC, record_id DESC";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                List<HealthRecord> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(map(rs));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw wrap("read the health records", e);
        }
    }

    @Override
    public Optional<HealthRecord> findById(int recordId) throws AppException {
        String sql = "SELECT " + COLUMNS + " FROM health_records WHERE record_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, recordId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw wrap("read the health record", e);
        }
    }

    @Override
    public HealthRecord save(HealthRecord r) throws AppException {
        String sql = "INSERT INTO health_records (patient_id, record_type, title, description, recorded_on) VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getPatientId());
            ps.setString(2, r.getType().name());
            ps.setString(3, r.getTitle());
            ps.setString(4, r.getDescription());
            ps.setDate(5, Date.valueOf(r.getRecordedOn()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    r.setRecordId(keys.getInt(1));
                }
            }
            return r;
        } catch (SQLException e) {
            throw wrap("save the health record", e);
        }
    }

    @Override
    public void delete(int patientId, int recordId) throws AppException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM health_records WHERE record_id = ? AND patient_id = ?")) {
            ps.setInt(1, recordId);
            ps.setInt(2, patientId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("delete the health record", e);
        }
    }

    private static HealthRecord map(ResultSet rs) throws SQLException {
        return new HealthRecord(rs.getInt("record_id"), rs.getInt("patient_id"),
                RecordType.valueOf(rs.getString("record_type")), rs.getString("title"), rs.getString("description"),
                rs.getDate("recorded_on").toLocalDate());
    }

    private static DataAccessException wrap(String action, SQLException e) {
        LOG.log(Level.SEVERE, "Database error while trying to " + action, e);
        return new DataAccessException("Could not " + action + ".", e);
    }
}
