package com.healthconsult.service;

import com.healthconsult.dao.MessageDao;
import com.healthconsult.dao.MessageDaoImpl;
import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Conversation;
import com.healthconsult.model.Message;
import com.healthconsult.model.MessageThread;
import com.healthconsult.model.MessageUser;
import com.healthconsult.model.Role;
import com.healthconsult.util.Validator;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Secure messaging between a patient and a professional. The two may talk only if they have (or had) at least one
 * appointment together, in any status. Anyone else gets "Conversation not found." so a stranger cannot tell
 * whether a user or a conversation exists. Message bodies are never logged.
 */
public class MessageService {

    static final int BODY_MAX = 1000;
    static final int PREVIEW_MAX = 60;
    static final int THREAD_LIMIT = 100;
    static final String NOT_FOUND = "Conversation not found.";
    private static final DateTimeFormatter TIME_LABEL = DateTimeFormatter.ofPattern("dd MMM, HH:mm", Locale.ENGLISH);

    private final MessageDao dao;
    private final Clock clock;

    public MessageService() {
        this(new MessageDaoImpl(), Clock.system(BookingService.APP_ZONE));
    }

    MessageService(MessageDao dao, Clock clock) {
        this.dao = dao;
        this.clock = clock;
    }

    /** The user's inbox: one row per partner, newest message first, with the user's unread count per partner. */
    public List<Conversation> conversationsOf(int userId) throws AppException {
        List<Message> latest = dao.findLatestPerPartner(userId);
        Map<Integer, Integer> unread = dao.countUnreadBySender(userId);
        List<Integer> partnerIds = new ArrayList<>();
        for (Message m : latest) {
            partnerIds.add(partnerOf(m, userId));
        }
        Map<Integer, MessageUser> users = dao.findUsers(partnerIds);
        List<Conversation> rows = new ArrayList<>();
        for (Message m : latest) {
            int partnerId = partnerOf(m, userId);
            MessageUser u = users.get(partnerId);
            rows.add(new Conversation(partnerId, u == null || u.getName() == null ? "user #" + partnerId : u.getName(),
                    preview(m.getBody()), m.getSentAt(), label(m.getSentAt()), m.getSenderId() == userId,
                    unread.getOrDefault(partnerId, 0)));
        }
        rows.sort((a, b) -> b.getLastSentAt().compareTo(a.getLastSentAt()));
        return rows;
    }

    /** People this user may start a conversation with: everyone on the other side of one of their appointments. */
    public List<MessageUser> partnersOf(int userId) throws AppException {
        return dao.findAppointmentPartners(userId);
    }

    /** Opens the thread (newest 100 messages, oldest first) and marks the partner's messages to this user as read. */
    public MessageThread openThread(int userId, int partnerId) throws AppException {
        MessageUser partner = requirePartner(userId, partnerId);
        dao.markRead(userId, partnerId, LocalDateTime.now(clock));
        List<Message> found = new ArrayList<>(dao.findThread(userId, partnerId, THREAD_LIMIT + 1));
        boolean truncated = found.size() > THREAD_LIMIT;
        List<Message> shown = truncated ? new ArrayList<>(found.subList(found.size() - THREAD_LIMIT, found.size())) : found;
        for (Message m : shown) {
            m.setMine(m.getSenderId() == userId);
            m.setTimeLabel(label(m.getSentAt()));
        }
        return new MessageThread(partnerId, partner.getName(), shown, truncated);
    }

    /**
     * Sends a message.
     *
     * @throws ValidationException body empty after trimming, or longer than 1000 characters (field "body")
     * @throws AppException        "Conversation not found." if the two users may not message each other
     */
    public Message send(int userId, int partnerId, String body) throws AppException {
        requirePartner(userId, partnerId);
        String clean = Validator.trim(body);
        if (clean.isEmpty()) {
            throw new ValidationException("body", "Write a message before sending.");
        }
        if (clean.length() > BODY_MAX) {
            throw new ValidationException("body", "A message can be at most 1000 characters.");
        }
        return dao.save(new Message(0, userId, partnerId, clean, LocalDateTime.now(clock), null));
    }

    /** All unread incoming messages of this user (dashboard card). */
    public int unreadCount(int userId) throws AppException {
        return dao.countUnread(userId);
    }

    private MessageUser requirePartner(int userId, int partnerId) throws AppException {
        if (userId == partnerId) {
            throw new AppException(NOT_FOUND);
        }
        MessageUser me = dao.findUser(userId).orElse(null);
        MessageUser partner = dao.findUser(partnerId).orElse(null);
        if (me == null || partner == null) {
            throw new AppException(NOT_FOUND);
        }
        int patientId;
        int professionalId;
        if (me.getRole() == Role.PATIENT && partner.getRole() == Role.PROFESSIONAL) {
            patientId = userId;
            professionalId = partnerId;
        } else if (me.getRole() == Role.PROFESSIONAL && partner.getRole() == Role.PATIENT) {
            patientId = partnerId;
            professionalId = userId;
        } else {
            throw new AppException(NOT_FOUND);
        }
        if (!dao.haveAppointmentTogether(patientId, professionalId)) {
            throw new AppException(NOT_FOUND);
        }
        return partner;
    }

    private static int partnerOf(Message m, int userId) {
        return m.getSenderId() == userId ? m.getRecipientId() : m.getSenderId();
    }

    private static String label(LocalDateTime t) {
        return t == null ? "" : TIME_LABEL.format(t);
    }

    static String preview(String body) {
        if (body == null) {
            return "";
        }
        return body.length() <= PREVIEW_MAX ? body : body.substring(0, PREVIEW_MAX) + "…";
    }
}
