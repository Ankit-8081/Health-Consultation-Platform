package com.healthconsult.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Login rate limiting: {@value #MAX_FAILURES} failed logins for the same email lock that email for
 * {@value #LOCK_MINUTES} minutes. Kept in memory (resets when Tomcat restarts), which is enough for one server.
 * The key is any email text, known or not, so the lock does not reveal which accounts exist.
 */
public class LoginAttemptTracker {

    public static final int MAX_FAILURES = 5;
    public static final int LOCK_MINUTES = 5;
    private static final int PURGE_ABOVE = 10_000;

    private static final class Entry {
        int failures;
        Instant lockedUntil;
    }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptTracker(Clock clock) {
        this.clock = clock;
    }

    /** Whole minutes (at least 1) still to wait, or 0 when the email may try to log in. */
    public int minutesLocked(String email) {
        Entry e = entries.get(key(email));
        if (e == null) {
            return 0;
        }
        synchronized (e) {
            if (e.lockedUntil == null) {
                return 0;
            }
            Instant now = clock.instant();
            if (!now.isBefore(e.lockedUntil)) {
                entries.remove(key(email), e);   // lock over: start fresh
                return 0;
            }
            long seconds = Duration.between(now, e.lockedUntil).getSeconds();
            return (int) Math.max(1, (seconds + 59) / 60);
        }
    }

    public void recordFailure(String email) {
        if (entries.size() > PURGE_ABOVE) {
            purgeExpired();
        }
        Entry e = entries.computeIfAbsent(key(email), k -> new Entry());
        synchronized (e) {
            e.failures++;
            if (e.failures >= MAX_FAILURES) {
                e.lockedUntil = clock.instant().plus(Duration.ofMinutes(LOCK_MINUTES));
            }
        }
    }

    public void recordSuccess(String email) {
        entries.remove(key(email));
    }

    private void purgeExpired() {
        Instant now = clock.instant();
        for (Iterator<Map.Entry<String, Entry>> it = entries.entrySet().iterator(); it.hasNext(); ) {
            Entry e = it.next().getValue();
            if (e.lockedUntil != null && !now.isBefore(e.lockedUntil)) {
                it.remove();
            }
        }
    }

    private static String key(String email) {
        return email == null ? "" : email.trim().toLowerCase(java.util.Locale.ROOT);
    }
}
