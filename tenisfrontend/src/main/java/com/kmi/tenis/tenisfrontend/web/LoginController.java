package com.kmi.tenis.tenisfrontend.web;

import com.kmi.tenis.tenisfrontend.security.AuthContext;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

@Controller
@RequiredArgsConstructor
public class LoginController {

    private final WebClient backendWebClient;
    private final AuthContext authContext;
    private final HttpSession session;

    @GetMapping("/login")
    public String loginForm(@RequestParam(value = "next", required = false) String next, Model model) {
        model.addAttribute("next", next);
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          @RequestParam(required = false) String next,
                          Model model) {

        try {
            // Construimos el header Basic
            String token = Base64.getEncoder()
                    .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));

            // Validamos contra el backend y obtenemos datos del usuario
            @SuppressWarnings("unchecked")
            Map<String, Object> user = backendWebClient.get()
                    .uri("/api/auth/me")
                    .headers(h -> h.set(HttpHeaders.AUTHORIZATION, "Basic " + token))
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError,
                            resp -> Mono.error(new RuntimeException("Credenciales inválidas")))
                    .onStatus(HttpStatusCode::is5xxServerError,
                            resp -> Mono.error(new RuntimeException("Backend no disponible")))
                    .bodyToMono(Map.class)
                    .block();

            // Guarda credenciales en sesión (AuthContext las usará en cada llamada al backend)
            authContext.store(username, password);

            // Guarda userId en sesión para usarlo en checkout
            if (user != null) {
                Object id = user.get("id");
                if (id instanceof Number n) {
                    session.setAttribute("auth.userId", n.longValue());
                }
                // Mostrar el nombre en el navbar
                Object fullName = user.get("fullName");
                if (fullName instanceof String fn && !fn.isBlank()) {
                    session.setAttribute("auth.fullName", fn);
                }
            }

            return "redirect:" + (next != null && !next.isBlank() ? next : "/productos");

        } catch (Exception ex) {
            model.addAttribute("error", "Usuario o contraseña incorrectos");
            model.addAttribute("next", next);
            return "login";
        }
    }

    @PostMapping("/logout")
    public String logout(@RequestParam(required = false) String next) {
        // limpia credenciales guardadas por AuthContext
        authContext.clear();
        // Limpia también los extras
        session.removeAttribute("auth.userId");
        session.removeAttribute("auth.fullName");
        return "redirect:" + (next != null && !next.isBlank() ? next : "/productos");
    }
}
