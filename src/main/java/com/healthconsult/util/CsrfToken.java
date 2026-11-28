package com.healthconsult.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Creates and checks the per-session CSRF token. No servlet classes here, so it is easy to unit test. */
public final class CsrfToken {

    /** Session attribute that holds the token; JSPs read it as ${sessionScope.csrfToken}. */
    public static final String SESSION_ATTR = "csrfToken";
    /** Name of the hidden form field. */
    public static final String PARAM = "_csrf";

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int BYTES = 32;

    private CsrfToken() {
    }

    /** A new unguessable URL-safe token (43 characters). */
    public static String generate() {
        byte[] bytes = new byte[BYTES];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /** True only when both values exist and are equal. Compares in constant time. */
    public static boolean matches(String expected, String actual) {
        if (expected == null || actual == null || expected.isEmpty()) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }

    /** Only these methods change data and must carry a token. */
    public static boolean needsCheck(String httpMethod) {
        return "POST".equalsIgnoreCase(httpMethod) || "PUT".equalsIgnoreCase(httpMethod)
                || "DELETE".equalsIgnoreCase(httpMethod) || "PATCH".equalsIgnoreCase(httpMethod);
    }
}
