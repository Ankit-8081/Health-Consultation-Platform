package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoginAttemptTrackerTest {

    /** A clock the test can move forward. */
    static final class MutableClock extends Clock {
        private Instant now = Instant.parse("2026-11-29T10:00:00Z");
        void advanceSeconds(long s) { now = now.plusSeconds(s); }
        @Override public ZoneId getZone() { return ZoneId.of("UTC"); }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    private MutableClock clock;
    private LoginAttemptTracker tracker;

    @BeforeEach
    void setUp() {
        clock = new MutableClock();
        tracker = new LoginAttemptTracker(clock);
    }

    private void fail(String email, int times) {
        for (int i = 0; i < times; i++) tracker.recordFailure(email);
    }

    @Test
    void fourFailuresDoNotLock() {
        fail("a@x.com", 4);
        assertEquals(0, tracker.minutesLocked("a@x.com"));
    }

    @Test
    void fifthFailureLocksForFiveMinutes() {
        fail("a@x.com", 5);
        assertEquals(5, tracker.minutesLocked("a@x.com"));
    }

    @Test
    void remainingTimeCountsDownAndRoundsUp() {
        fail("a@x.com", 5);
        clock.advanceSeconds(121);   // 2 min 1 s gone, 2 min 59 s left
        assertEquals(3, tracker.minutesLocked("a@x.com"));
        clock.advanceSeconds(170);   // 9 s left
        assertEquals(1, tracker.minutesLocked("a@x.com"));
    }

    @Test
    void lockEndsAfterFiveMinutesAndCountersStartFresh() {
        fail("a@x.com", 5);
        clock.advanceSeconds(300);
        assertEquals(0, tracker.minutesLocked("a@x.com"));
        fail("a@x.com", 4);
        assertEquals(0, tracker.minutesLocked("a@x.com"));
    }

    @Test
    void successClearsTheFailures() {
        fail("a@x.com", 4);
        tracker.recordSuccess("a@x.com");
        fail("a@x.com", 4);
        assertEquals(0, tracker.minutesLocked("a@x.com"));
    }

    @Test
    void emailsAreCountedSeparatelyAndIgnoreCase() {
        fail("A@x.com", 5);
        assertEquals(5, tracker.minutesLocked("  a@X.COM "));
        assertEquals(0, tracker.minutesLocked("b@x.com"));
    }
}
