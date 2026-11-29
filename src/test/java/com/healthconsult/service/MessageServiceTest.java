package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.exception.AppException;
import com.healthconsult.exception.ValidationException;
import com.healthconsult.model.Conversation;
import com.healthconsult.model.Message;
import com.healthconsult.model.MessageThread;
import com.healthconsult.model.Role;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MessageServiceTest {

    private static final int PATIENT = 5;
    private static final int PATIENT2 = 6;
    private static final int DOCTOR = 2;
    private static final int DOCTOR2 = 3;
    private static final LocalDateTime NOW = Fakes2.TODAY.atTime(10, 0);

    private Fakes5.FakeMessageDao dao;
    private MessageService service;

    @BeforeEach
    void setUp() {
        dao = new Fakes5.FakeMessageDao();
        dao.addUser(PATIENT, "Asha Patient", Role.PATIENT);
        dao.addUser(PATIENT2, "Ben Outsider", Role.PATIENT);
        dao.addUser(DOCTOR, "Dr Rao", Role.PROFESSIONAL);
        dao.addUser(DOCTOR2, "Dr Iyer", Role.PROFESSIONAL);
        dao.addUser(1, "Admin", Role.ADMIN);
        dao.addAppointment(PATIENT, DOCTOR);
        service = new MessageService(dao, Fakes2.clock());
    }

    private void assertNotFound(AppException e) {
        assertEquals(MessageService.NOT_FOUND, e.getMessage());
    }

    @Test
    void patientAndProfessionalWithAnAppointmentCanMessageBothWays() throws Exception {
        Message a = service.send(PATIENT, DOCTOR, "Hello doctor");
        Message b = service.send(DOCTOR, PATIENT, "Hello patient");
        assertTrue(a.getMessageId() > 0);
        assertEquals(PATIENT, a.getSenderId());
        assertEquals(DOCTOR, a.getRecipientId());
        assertEquals(NOW, a.getSentAt());
        assertNull(a.getReadAt());
        assertEquals(PATIENT, b.getRecipientId());
    }

    @Test
    void outsiderWithoutAppointmentIsDenied() {
        assertNotFound(assertThrows(AppException.class, () -> service.send(PATIENT2, DOCTOR, "hi")));
        assertNotFound(assertThrows(AppException.class, () -> service.send(PATIENT, DOCTOR2, "hi")));
        assertNotFound(assertThrows(AppException.class, () -> service.openThread(PATIENT2, DOCTOR)));
        assertNotFound(assertThrows(AppException.class, () -> service.openThread(DOCTOR2, PATIENT)));
        assertTrue(dao.messages.isEmpty());
    }

    @Test
    void outsiderCannotReadAnExistingThreadAndItIsNotMarkedRead() throws Exception {
        dao.add(PATIENT, DOCTOR, "private", NOW, null);
        assertNotFound(assertThrows(AppException.class, () -> service.openThread(DOCTOR2, PATIENT)));
        assertNotFound(assertThrows(AppException.class, () -> service.openThread(PATIENT2, DOCTOR)));
        assertNull(dao.messages.get(0).getReadAt());
    }

    @Test
    void sameRoleSelfUnknownAndAdminPairsAreDenied() {
        dao.addAppointment(PATIENT, PATIENT2);
        assertNotFound(assertThrows(AppException.class, () -> service.send(PATIENT, PATIENT2, "hi")));
        assertNotFound(assertThrows(AppException.class, () -> service.send(PATIENT, PATIENT, "hi")));
        assertNotFound(assertThrows(AppException.class, () -> service.send(PATIENT, 999, "hi")));
        assertNotFound(assertThrows(AppException.class, () -> service.send(1, DOCTOR, "hi")));
        assertNotFound(assertThrows(AppException.class, () -> service.send(DOCTOR, DOCTOR2, "hi")));
    }

    @Test
    void bodyIsTrimmed() throws Exception {
        Message m = service.send(PATIENT, DOCTOR, "   hello  \n");
        assertEquals("hello", m.getBody());
        assertEquals("hello", dao.messages.get(0).getBody());
    }

    @Test
    void emptyOrBlankBodyIsRejected() {
        for (String body : new String[] {null, "", "   \n\t "}) {
            ValidationException e = assertThrows(ValidationException.class, () -> service.send(PATIENT, DOCTOR, body));
            assertTrue(e.getErrors().containsKey("body"));
        }
        assertTrue(dao.messages.isEmpty());
    }

    @Test
    void bodyLimitIs1000CharactersAfterTrimming() throws Exception {
        String max = "x".repeat(1000);
        assertEquals(1000, service.send(PATIENT, DOCTOR, "  " + max + "  ").getBody().length());
        ValidationException e = assertThrows(ValidationException.class, () -> service.send(PATIENT, DOCTOR, "x".repeat(1001)));
        assertTrue(e.getErrors().containsKey("body"));
        assertEquals(1, dao.messages.size());
    }

    @Test
    void permissionIsCheckedBeforeBodyValidation() {
        assertNotFound(assertThrows(AppException.class, () -> service.send(PATIENT2, DOCTOR, "")));
    }

    @Test
    void openingAThreadMarksIncomingMessagesReadButNotOutgoing() throws Exception {
        Message incoming = dao.add(DOCTOR, PATIENT, "take rest", NOW.minusHours(2), null);
        Message outgoing = dao.add(PATIENT, DOCTOR, "thanks", NOW.minusHours(1), null);
        MessageThread t = service.openThread(PATIENT, DOCTOR);
        assertEquals(NOW, incoming.getReadAt());
        assertNull(outgoing.getReadAt());
        assertEquals(2, t.getMessages().size());
        assertEquals("Dr Rao", t.getPartnerName());
        assertEquals(DOCTOR, t.getPartnerId());
    }

    @Test
    void openingDoesNotTouchMessagesFromOtherPartners() throws Exception {
        dao.addAppointment(PATIENT, DOCTOR2);
        Message other = dao.add(DOCTOR2, PATIENT, "other doctor", NOW.minusHours(1), null);
        dao.add(DOCTOR, PATIENT, "this doctor", NOW.minusHours(2), null);
        service.openThread(PATIENT, DOCTOR);
        assertNull(other.getReadAt());
        assertEquals(1, service.unreadCount(PATIENT));
    }

    @Test
    void threadIsOldestFirstAndFlagsOwnMessages() throws Exception {
        dao.add(DOCTOR, PATIENT, "second", NOW.minusHours(2), null);
        dao.add(PATIENT, DOCTOR, "first", NOW.minusHours(3), null);
        dao.add(PATIENT, DOCTOR, "third", NOW.minusHours(1), null);
        List<Message> msgs = service.openThread(PATIENT, DOCTOR).getMessages();
        assertEquals(List.of("first", "second", "third"), msgs.stream().map(Message::getBody).toList());
        assertTrue(msgs.get(0).isMine());
        assertFalse(msgs.get(1).isMine());
        assertNotNull(msgs.get(0).getTimeLabel());
        assertEquals("26 Nov, 07:00", msgs.get(0).getTimeLabel());
    }

    @Test
    void threadShowsOnlyTheLatest100() throws Exception {
        for (int i = 1; i <= 105; i++) {
            dao.add(PATIENT, DOCTOR, "m" + i, NOW.minusMinutes(200 - i), null);
        }
        MessageThread t = service.openThread(PATIENT, DOCTOR);
        assertEquals(100, t.getMessages().size());
        assertTrue(t.isTruncated());
        assertEquals("m6", t.getMessages().get(0).getBody());
        assertEquals("m105", t.getMessages().get(99).getBody());
    }

    @Test
    void exactly100MessagesIsNotTruncated() throws Exception {
        for (int i = 1; i <= 100; i++) {
            dao.add(PATIENT, DOCTOR, "m" + i, NOW.minusMinutes(200 - i), null);
        }
        MessageThread t = service.openThread(PATIENT, DOCTOR);
        assertEquals(100, t.getMessages().size());
        assertFalse(t.isTruncated());
    }

    @Test
    void unreadCountsFollowSendingAndReading() throws Exception {
        assertEquals(0, service.unreadCount(DOCTOR));
        service.send(PATIENT, DOCTOR, "one");
        service.send(PATIENT, DOCTOR, "two");
        assertEquals(2, service.unreadCount(DOCTOR));
        assertEquals(0, service.unreadCount(PATIENT));
        service.openThread(DOCTOR, PATIENT);
        assertEquals(0, service.unreadCount(DOCTOR));
    }

    @Test
    void inboxShowsLatestPreviewUnreadAndNewestFirst() throws Exception {
        dao.addAppointment(PATIENT, DOCTOR2);
        dao.add(DOCTOR, PATIENT, "older from Rao", NOW.minusDays(1), null);
        dao.add(DOCTOR2, PATIENT, "y".repeat(80), NOW.minusHours(1), null);
        dao.add(DOCTOR2, PATIENT, "latest from Iyer", NOW.minusMinutes(30), null);
        dao.add(PATIENT, DOCTOR, "my reply to Rao", NOW.minusHours(5), NOW.minusHours(4));
        List<Conversation> inbox = service.conversationsOf(PATIENT);
        assertEquals(2, inbox.size());
        assertEquals("Dr Iyer", inbox.get(0).getPartnerName());
        assertEquals(2, inbox.get(0).getUnread());
        assertEquals("latest from Iyer", inbox.get(0).getPreview());
        assertFalse(inbox.get(0).isLastFromMe());
        assertEquals("Dr Rao", inbox.get(1).getPartnerName());
        assertEquals(1, inbox.get(1).getUnread());
        assertEquals("my reply to Rao", inbox.get(1).getPreview());
        assertTrue(inbox.get(1).isLastFromMe());
    }

    @Test
    void inboxPreviewIsCutAt60CharactersAndMarksOwnLastMessage() throws Exception {
        dao.add(PATIENT, DOCTOR, "z".repeat(100), NOW, null);
        Conversation c = service.conversationsOf(PATIENT).get(0);
        assertEquals(61, c.getPreview().length());
        assertTrue(c.getPreview().endsWith("…"));
        assertTrue(c.isLastFromMe());
        assertEquals(0, c.getUnread());
        assertEquals(1, service.conversationsOf(DOCTOR).get(0).getUnread());
    }

    @Test
    void inboxOfAUserWithoutMessagesIsEmpty() throws Exception {
        assertTrue(service.conversationsOf(PATIENT2).isEmpty());
    }

    @Test
    void inboxNeverContainsOtherPeoplesConversations() throws Exception {
        dao.add(PATIENT, DOCTOR, "between them", NOW, null);
        assertTrue(service.conversationsOf(DOCTOR2).isEmpty());
        assertTrue(service.conversationsOf(PATIENT2).isEmpty());
    }

    @Test
    void startablePartnersAreTheOtherSideOfAppointments() throws Exception {
        dao.addAppointment(PATIENT, DOCTOR2);
        assertEquals(List.of("Dr Iyer", "Dr Rao"), service.partnersOf(PATIENT).stream().map(p -> p.getName()).toList());
        assertEquals(List.of("Asha Patient"), service.partnersOf(DOCTOR).stream().map(p -> p.getName()).toList());
        assertTrue(service.partnersOf(PATIENT2).isEmpty());
    }

    @Test
    void previewHelperHandlesNullAndShortText() {
        assertEquals("", MessageService.preview(null));
        assertEquals("short", MessageService.preview("short"));
    }
}
