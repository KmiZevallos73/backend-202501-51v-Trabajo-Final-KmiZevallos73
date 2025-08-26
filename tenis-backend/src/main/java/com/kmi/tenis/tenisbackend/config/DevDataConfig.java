package com.kmi.tenis.tenisbackend.config;

import com.kmi.tenis.tenisbackend.domain.Role;
import com.kmi.tenis.tenisbackend.domain.User;
import com.kmi.tenis.tenisbackend.repo.RoleRepository;
import com.kmi.tenis.tenisbackend.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DevDataConfig {

    @Bean
    CommandLineRunner initUsers(UserRepository userRepo,
                                RoleRepository roleRepo,
                                PasswordEncoder encoder) {
        return args -> {
            // Asegura roles
            Role rUser  = roleRepo.findByName("ROLE_USER").orElseGet(() -> roleRepo.save(new Role(null, "ROLE_USER")));
            Role rAdmin = roleRepo.findByName("ROLE_ADMIN").orElseGet(() -> roleRepo.save(new Role(null, "ROLE_ADMIN")));

            // Admin
            userRepo.findByUsername("admin").ifPresent(u -> {
                u.setPassword(encoder.encode("123456"));
                u.setEnabled(true);
                u.setRoles(Set.of(rAdmin));
                userRepo.save(u);
            });

            // Camila
            userRepo.findByUsername("camila").ifPresent(u -> {
                u.setPassword(encoder.encode("123456"));
                u.setEnabled(true);
                u.setRoles(Set.of(rUser));
                userRepo.save(u);
            });
        };
    }
}
