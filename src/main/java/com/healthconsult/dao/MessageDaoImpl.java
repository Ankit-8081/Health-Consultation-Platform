package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.DataAccessException;
import com.healthconsult.model.Message;
import com.healthconsult.model.MessageUser;
import com.healthconsult.model.Role;
import com.healthconsult.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** JDBC for the {@code messages} table. All SQL uses PreparedStatement. Message bodies are never logged. */
public class MessageDaoImpl implements MessageDao {

    private static final Logger LOG = Logger.getLogger(MessageDaoImpl.class.getName());
    private static final String MESSAGE_COLUMNS = "message_id, sender_id, recipient_id, body, sent_at, read_at";

    @Override
    public Optional<MessageUser> findUser(int userId) throws AppException {
        String sql = "SELECT user_id, full_name, role FROM users WHERE user_id = ?";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapUser(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw wrap("read the user", e);
        }
    }

    @Override
    public Map<Integer, MessageUser> findUsers(Collection<Integer> userIds) throws AppException {
        Map<Integer, MessageUser> users = new LinkedHashMap<>();
        if (userIds.isEmpty()) {
            return users;
        }
        List<Integer> ids = new ArrayList<>(new LinkedHashSet<>(userIds));
        String sql = "SELECT user_id, full_name, role FROM users WHERE user_id IN ("
                + String.join(",", java.util.Collections.nCopies(ids.size(), "?")) + ")";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < ids.size(); i++) {
                ps.setInt(i + 1, ids.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MessageUser u = mapUser(rs);
                    users.put(u.getId(), u);
                }
            }
            return users;
        } catch (SQLException e) {
            throw wrap("read the users", e);
        }
    }

    @Override
    public boolean haveAppointmentTogether(int patientId, int professionalId) throws AppException {
        String sql = "SELECT 1 FROM appointments WHERE patient_id = ? AND professional_id = ? LIMIT 1";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.setInt(2, professionalId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw wrap("check the appointments", e);
        }
    }

    @Override
    public List<MessageUser> findAppointmentPartners(int userId) throws AppException {
        String sql = "SELECT DISTINCT u.user_id, u.full_name, u.role FROM appointments a "
                + "JOIN users u ON u.user_id = IF(a.patient_id = ?, a.professional_id, a.patient_id) "
                + "WHERE a.patient_id = ? OR a.professional_id = ? ORDER BY u.full_name, u.user_id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                List<MessageUser> rows = new ArrayList<>();
                while (rs.next()) {
                    rows.add(mapUser(rs));
                }
                return rows;
            }
        } catch (SQLException e) {
            throw wrap("read the appointment partners", e);
        }
    }

    @Override
    public List<Message> findLatestPerPartner(int userId) throws AppException {
        String sql = "SELECT " + MESSAGE_COLUMNS + " FROM messages WHERE message_id IN ("
                + "SELECT MAX(x.message_id) FROM messages x WHERE x.sender_id = ? OR x.recipient_id = ? "
                + "GROUP BY IF(x.sender_id = ?, x.recipient_id, x.sender_id)) "
                + "ORDER BY sent_at DESC, message_id DESC";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ps.setInt(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return readMessages(rs);
            }
        } catch (SQLException e) {
            throw wrap("read the conversations", e);
        }
    }

    @Override
    public Map<Integer, Integer> countUnreadBySender(int userId) throws AppException {
        String sql = "SELECT sender_id, COUNT(*) AS unread FROM messages "
                + "WHERE recipient_id = ? AND read_at IS NULL GROUP BY sender_id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                Map<Integer, Integer> counts = new LinkedHashMap<>();
                while (rs.next()) {
                    counts.put(rs.getInt("sender_id"), rs.getInt("unread"));
                }
                return counts;
            }
        } catch (SQLException e) {
            throw wrap("count the unread messages", e);
        }
    }

    @Override
    public int countUnread(int userId) throws AppException {
        String sql = "SELECT COUNT(*) FROM messages WHERE recipient_id = ? AND read_at IS NULL";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw wrap("count the unread messages", e);
        }
    }

    @Override
    public List<Message> findThread(int userId, int partnerId, int limit) throws AppException {
        String sql = "SELECT * FROM (SELECT " + MESSAGE_COLUMNS + " FROM messages "
                + "WHERE (sender_id = ? AND recipient_id = ?) OR (sender_id = ? AND recipient_id = ?) "
                + "ORDER BY sent_at DESC, message_id DESC LIMIT ?) newest ORDER BY sent_at, message_id";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, partnerId);
            ps.setInt(3, partnerId);
            ps.setInt(4, userId);
            ps.setInt(5, limit);
            try (ResultSet rs = ps.executeQuery()) {
                return readMessages(rs);
            }
        } catch (SQLException e) {
            throw wrap("read the messages", e);
        }
    }

    @Override
    public Message save(Message message) throws AppException {
        String sql = "INSERT INTO messages (sender_id, recipient_id, body, sent_at) VALUES (?, ?, ?, ?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, message.getSenderId());
            ps.setInt(2, message.getRecipientId());
            ps.setString(3, message.getBody());
            ps.setTimestamp(4, Timestamp.valueOf(message.getSentAt()));
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    message.setMessageId(keys.getInt(1));
                }
            }
            return message;
        } catch (SQLException e) {
            throw wrap("save the message", e);
        }
    }

    @Override
    public int markRead(int recipientId, int senderId, LocalDateTime readAt) throws AppException {
        String sql = "UPDATE messages SET read_at = ? WHERE recipient_id = ? AND sender_id = ? AND read_at IS NULL";
        try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(readAt));
            ps.setInt(2, recipientId);
            ps.setInt(3, senderId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw wrap("mark the messages as read", e);
        }
    }

    private static List<Message> readMessages(ResultSet rs) throws SQLException {
        List<Message> rows = new ArrayList<>();
        while (rs.next()) {
            Timestamp sent = rs.getTimestamp("sent_at");
            Timestamp read = rs.getTimestamp("read_at");
            rows.add(new Message(rs.getInt("message_id"), rs.getInt("sender_id"), rs.getInt("recipient_id"),
                    rs.getString("body"), sent == null ? null : sent.toLocalDateTime(),
                    read == null ? null : read.toLocalDateTime()));
        }
        return rows;
    }

    private static MessageUser mapUser(ResultSet rs) throws SQLException {
        return new MessageUser(rs.getInt("user_id"), rs.getString("full_name"),
                Role.fromName(rs.getString("role")).orElse(null));
    }

    private static DataAccessException wrap(String action, SQLException e) {
        LOG.log(Level.SEVERE, "Database error while trying to " + action, e);
        return new DataAccessException("Could not " + action + ".", e);
    }
}
