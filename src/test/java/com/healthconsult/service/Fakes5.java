package com.healthconsult.service;

import com.healthconsult.dao.MessageDao;
import com.healthconsult.model.Message;
import com.healthconsult.model.MessageUser;
import com.healthconsult.model.Role;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

/** In-memory stand-in for the messaging DAO. */
final class Fakes5 {

    private Fakes5() {
    }

    static class FakeMessageDao implements MessageDao {
        final Map<Integer, MessageUser> users = new LinkedHashMap<>();
        /** "patientId:professionalId" pairs that have an appointment together. */
        final Set<String> appointments = new HashSet<>();
        final List<Message> messages = new ArrayList<>();
        private final AtomicInteger ids = new AtomicInteger(1);

        void addUser(int id, String name, Role role) { users.put(id, new MessageUser(id, name, role)); }
        void addAppointment(int patientId, int professionalId) { appointments.add(patientId + ":" + professionalId); }

        Message add(int from, int to, String body, LocalDateTime at, LocalDateTime readAt) {
            Message m = new Message(ids.getAndIncrement(), from, to, body, at, readAt);
            messages.add(m);
            return m;
        }

        @Override public Optional<MessageUser> findUser(int userId) { return Optional.ofNullable(users.get(userId)); }

        @Override public Map<Integer, MessageUser> findUsers(Collection<Integer> userIds) {
            Map<Integer, MessageUser> out = new LinkedHashMap<>();
            for (int id : userIds) {
                if (users.containsKey(id)) {
                    out.put(id, users.get(id));
                }
            }
            return out;
        }

        @Override public boolean haveAppointmentTogether(int patientId, int professionalId) {
            return appointments.contains(patientId + ":" + professionalId);
        }

        @Override public List<MessageUser> findAppointmentPartners(int userId) {
            List<MessageUser> out = new ArrayList<>();
            for (String pair : appointments) {
                String[] p = pair.split(":");
                int patient = Integer.parseInt(p[0]);
                int pro = Integer.parseInt(p[1]);
                if (patient == userId) {
                    out.add(users.get(pro));
                } else if (pro == userId) {
                    out.add(users.get(patient));
                }
            }
            out.sort(Comparator.comparing(MessageUser::getName));
            return out;
        }

        @Override public List<Message> findLatestPerPartner(int userId) {
            Map<Integer, Message> latest = new LinkedHashMap<>();
            for (Message m : messages) {
                if (m.getSenderId() != userId && m.getRecipientId() != userId) {
                    continue;
                }
                int partner = m.getSenderId() == userId ? m.getRecipientId() : m.getSenderId();
                Message cur = latest.get(partner);
                if (cur == null || m.getMessageId() > cur.getMessageId()) {
                    latest.put(partner, m);
                }
            }
            List<Message> out = new ArrayList<>(latest.values());
            out.sort(Comparator.comparing(Message::getSentAt).reversed());
            return out;
        }

        @Override public Map<Integer, Integer> countUnreadBySender(int userId) {
            Map<Integer, Integer> out = new LinkedHashMap<>();
            for (Message m : messages) {
                if (m.getRecipientId() == userId && m.getReadAt() == null) {
                    out.merge(m.getSenderId(), 1, Integer::sum);
                }
            }
            return out;
        }

        @Override public int countUnread(int userId) {
            int n = 0;
            for (Message m : messages) {
                if (m.getRecipientId() == userId && m.getReadAt() == null) {
                    n++;
                }
            }
            return n;
        }

        @Override public List<Message> findThread(int userId, int partnerId, int limit) {
            List<Message> all = new ArrayList<>();
            for (Message m : messages) {
                boolean pair = (m.getSenderId() == userId && m.getRecipientId() == partnerId)
                        || (m.getSenderId() == partnerId && m.getRecipientId() == userId);
                if (pair) {
                    all.add(m);
                }
            }
            all.sort(Comparator.comparing(Message::getSentAt).thenComparingInt(Message::getMessageId));
            return new ArrayList<>(all.subList(Math.max(0, all.size() - limit), all.size()));
        }

        @Override public Message save(Message message) {
            message.setMessageId(ids.getAndIncrement());
            messages.add(message);
            return message;
        }

        @Override public int markRead(int recipientId, int senderId, LocalDateTime readAt) {
            int n = 0;
            for (Message m : messages) {
                if (m.getRecipientId() == recipientId && m.getSenderId() == senderId && m.getReadAt() == null) {
                    m.setReadAt(readAt);
                    n++;
                }
            }
            return n;
        }
    }
}
