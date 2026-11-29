package com.healthconsult.dao;

import com.healthconsult.exception.AppException;
import com.healthconsult.model.Message;
import com.healthconsult.model.MessageUser;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Data access for the {@code messages} table, plus the user and appointment reads the messaging rules need. */
public interface MessageDao {

    /** Id, name and role of one user, or empty if there is no such user. */
    Optional<MessageUser> findUser(int userId) throws AppException;

    /** Id, name and role of each of these users that exists. Key = user id. */
    Map<Integer, MessageUser> findUsers(Collection<Integer> userIds) throws AppException;

    /** True if at least one appointment (any status) exists between this patient and this professional. */
    boolean haveAppointmentTogether(int patientId, int professionalId) throws AppException;

    /** Every user on the other side of any appointment of this user (a patient gets doctors, a doctor gets patients), by name. */
    List<MessageUser> findAppointmentPartners(int userId) throws AppException;

    /** The newest message exchanged with each partner, any direction. */
    List<Message> findLatestPerPartner(int userId) throws AppException;

    /** Unread incoming messages of this user, per sender. Key = sender id. */
    Map<Integer, Integer> countUnreadBySender(int userId) throws AppException;

    /** All unread incoming messages of this user. */
    int countUnread(int userId) throws AppException;

    /** The newest {@code limit} messages between the two users, oldest first. */
    List<Message> findThread(int userId, int partnerId, int limit) throws AppException;

    /** Inserts the message and fills in its generated id. */
    Message save(Message message) throws AppException;

    /** Sets read_at on the unread messages that {@code senderId} sent to {@code recipientId}. */
    int markRead(int recipientId, int senderId, LocalDateTime readAt) throws AppException;
}
