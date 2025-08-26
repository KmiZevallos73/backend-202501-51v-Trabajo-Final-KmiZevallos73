package com.kmi.tenis.tenisfrontend.web;

import com.kmi.tenis.tenisfrontend.security.AuthContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModel {

    private final AuthContext authContext;
    private final HttpSession session;

    // ¿hay credenciales guardadas en sesión?
    @ModelAttribute("loggedIn")
    public boolean loggedIn() {
        return authContext.isLoggedIn();
    }

    // nombre de usuario (en caso de haber login)
    @ModelAttribute("username")
    public String username() {
        return authContext.getUsername();
    }

    // userId si se guarda al hacer login
    @ModelAttribute("userId")
    public Long userId() {
        Object v = session.getAttribute("auth.userId");
        return (v instanceof Long) ? (Long) v : null;
    }
}
