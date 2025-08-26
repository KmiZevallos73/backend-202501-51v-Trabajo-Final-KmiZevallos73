package com.kmi.tenis.tenisfrontend.security;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class AuthContext {

    private final HttpSession session;

    private static final String KEY_USER = "auth.user";
    private static final String KEY_PASS = "auth.pass";

    public void store(String username, String password) {
        session.setAttribute(KEY_USER, username);
        session.setAttribute(KEY_PASS, password);
    }

    public void clear() {
        session.removeAttribute(KEY_USER);
        session.removeAttribute(KEY_PASS);
    }

    public String getUsername() {
        return (String) session.getAttribute(KEY_USER);
    }

    public boolean isLoggedIn() {
        return session.getAttribute(KEY_USER) != null && session.getAttribute(KEY_PASS) != null;
    }

    public String basicAuthHeader() {
        String u = (String) session.getAttribute(KEY_USER);
        String p = (String) session.getAttribute(KEY_PASS);
        if (u == null || p == null) return null;
        String token = Base64.getEncoder().encodeToString((u + ":" + p).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    public void applyAuthHeader(HttpHeaders headers) {
        String h = basicAuthHeader();
        if (h != null) headers.set(HttpHeaders.AUTHORIZATION, h);
    }
}
