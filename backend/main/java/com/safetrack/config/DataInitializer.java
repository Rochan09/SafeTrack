package com.safetrack.config;

import com.safetrack.entity.Role;
import com.safetrack.entity.User;
import com.safetrack.repository.RoleRepository;
import com.safetrack.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Seeds the database with default roles and sample user accounts on startup.
 * Runs only if the roles / accounts don't already exist.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        seedUsers();
    }

    // ──────────────────────────────────────────────────────────────
    // Roles
    // ──────────────────────────────────────────────────────────────

    private void seedRoles() {
        List<String> roleNames = List.of("ROLE_EMPLOYEE", "ROLE_SAFETY_OFFICER", "ROLE_MANAGER", "ROLE_ADMIN");
        for (String name : roleNames) {
            if (roleRepository.findByName(name).isEmpty()) {
                roleRepository.save(Role.builder().name(name).build());
                log.info("Created role: {}", name);
            }
        }
    }

    // ──────────────────────────────────────────────────────────────
    // Sample users
    // ──────────────────────────────────────────────────────────────

    private void seedUsers() {
        createOrUpdateSeedUser("Admin User",     "admin@safetrack.com",    "Admin@1234",    "Management",  "ROLE_ADMIN");
        createOrUpdateSeedUser("Safety Officer", "officer@safetrack.com",  "Admin@1234",    "EHS",         "ROLE_SAFETY_OFFICER");
        createOrUpdateSeedUser("Manager User",   "manager@safetrack.com",  "Admin@1234",    "Management",  "ROLE_MANAGER");
        createOrUpdateSeedUser("John Employee",  "employee@safetrack.com", "Admin@1234",    "Operations",  "ROLE_EMPLOYEE");
    }

    private void createOrUpdateSeedUser(String name, String email, String rawPassword,
                                        String department, String roleName) {
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalStateException("Role not found: " + roleName));

        User user = userRepository.findByEmail(email)
                .map(existing -> {
                    existing.setName(name);
                    existing.setDepartment(department);
                    existing.setRole(role);
                    // Keep seeded demo credentials consistent across restarts.
                    if (!passwordEncoder.matches(rawPassword, existing.getPassword())) {
                        existing.setPassword(passwordEncoder.encode(rawPassword));
                    }
                    log.info("Updated seed user: {} ({})", email, roleName);
                    return existing;
                })
                .orElseGet(() -> {
                    User created = User.builder()
                            .name(name)
                            .email(email)
                            .password(passwordEncoder.encode(rawPassword))
                            .department(department)
                            .role(role)
                            .build();
                    log.info("Created seed user: {} ({})", email, roleName);
                    return created;
                });

        userRepository.save(user);
    }
}
