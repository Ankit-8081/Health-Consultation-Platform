package com.healthconsult.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.healthconsult.util.CsrfToken;
import org.junit.jupiter.api.Test;

class CsrfTokenTest {

    @Test
    void generatedTokensAreLongUrlSafeAndDifferent() {
        String a = CsrfToken.generate();
        String b = CsrfToken.generate();
        assertEquals(43, a.length());
        assertTrue(a.matches("[A-Za-z0-9_-]+"));
        assertFalse(a.equals(b));
    }

    @Test
    void matchingTokenIsAccepted() {
        String t = CsrfToken.generate();
        assertTrue(CsrfToken.matches(t, new String(t)));
    }

    @Test
    void missingWrongOrEmptyTokenIsRejected() {
        String t = CsrfToken.generate();
        assertFalse(CsrfToken.matches(t, null));
        assertFalse(CsrfToken.matches(t, ""));
        assertFalse(CsrfToken.matches(t, CsrfToken.generate()));
        assertFalse(CsrfToken.matches(null, t));
        assertFalse(CsrfToken.matches("", ""));
    }

    @Test
    void onlyDataChangingMethodsNeedAToken() {
        assertTrue(CsrfToken.needsCheck("POST"));
        assertTrue(CsrfToken.needsCheck("post"));
        assertTrue(CsrfToken.needsCheck("DELETE"));
        assertFalse(CsrfToken.needsCheck("GET"));
        assertFalse(CsrfToken.needsCheck("HEAD"));
    }
}
