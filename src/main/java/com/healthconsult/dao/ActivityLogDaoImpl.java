package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ActivityLogDaoImpl implements ActivityLogDao {

    private static final Logger LOG = Logger.getLogger(ActivityLogDaoImpl.class.getName());
    private static final int MAX_ACTION = 50;
    private static final int MAX_DETAILS = 255;

    @Override
    public void log(Integer userId, String action, String details) throws AppException {
        String sql = "INSERT INTO activity_log (user_id, action, details) VALUES (?, ?, ?)";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            if (userId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, userId);
            }
            ps.setString(2, cut(action, MAX_ACTION));
            ps.setString(3, cut(details, MAX_DETAILS));
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Database error while writing the activity log", e);
            throw new DataAccessException("Could not write the activity log.", e);
        }
    }

    private static String cut(String s, int max) {
        return s == null || s.length() <= max ? s : s.substring(0, max);
    }
}
