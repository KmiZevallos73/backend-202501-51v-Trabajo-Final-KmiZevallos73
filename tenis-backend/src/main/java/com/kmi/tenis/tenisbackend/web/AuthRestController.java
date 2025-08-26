package com.kmi.tenis.tenisbackend.web;

import com.kmi.tenis.tenisbackend.domain.User;
import com.kmi.tenis.tenisbackend.repo.UserRepository;
import com.kmi.tenis.tenisbackend.web.dto.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthRestController {

    private final UserRepository userRepository;

    @GetMapping("/me")
    public UserDto me(Authentication authentication) {
        // 1) ¿Hay autenticación y está autenticada?
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autenticado");
        }

        // 2) Obtén el username
        Object principal = authentication.getPrincipal();
        String username;
        if (principal instanceof UserDetails ud) {
            username = ud.getUsername();
        } else if (principal instanceof String s) {
            username = s;
        } else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Principal no reconocido");
        }

        // 3) Busca al usuario real en el dominio
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario no encontrado"));

        // 4) Mapea a DTO y retorna
        return new UserDto(user.getId(), user.getUsername(), user.getFullName(), user.getEmail());
    }
}
