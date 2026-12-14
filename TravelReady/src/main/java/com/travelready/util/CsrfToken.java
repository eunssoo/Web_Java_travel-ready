package com.travelready.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.http.HttpSession;

public final class CsrfToken {
    private static final String SESSION_KEY = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfToken() {
    }

    public static String getOrCreate(HttpSession session) {
        synchronized (session) {
            String token = (String) session.getAttribute(SESSION_KEY);
            if (token == null) {
                byte[] bytes = new byte[32];
                RANDOM.nextBytes(bytes);
                token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                session.setAttribute(SESSION_KEY, token);
            }
            return token;
        }
    }

    public static void rotate(HttpSession session) {
        synchronized (session) {
            session.removeAttribute(SESSION_KEY);
            getOrCreate(session);
        }
    }

    public static boolean matches(HttpSession session, String submitted) {
        if (session == null || submitted == null) {
            return false;
        }

        String saved = (String) session.getAttribute(SESSION_KEY);
        if (saved == null || saved.length() != submitted.length()) {
            return false;
        }
        return MessageDigest.isEqual(saved.getBytes(StandardCharsets.UTF_8),
                submitted.getBytes(StandardCharsets.UTF_8));
    }
}
