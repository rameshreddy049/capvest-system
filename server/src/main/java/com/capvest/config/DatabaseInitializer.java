package com.capvest.config;

import com.capvest.entity.Role;
import com.capvest.entity.User;
import com.capvest.enums.ERole;
import com.capvest.repository.RoleRepository;
import com.capvest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DatabaseInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner initDatabase() {
        return args -> {
            // Initialize roles if they don't exist
            for (ERole roleName : ERole.values()) {
                if (!roleRepository.existsByName(roleName)) {
                    Role role = new Role(roleName);
                    role.setDescription(roleName.name() + " role");
                    roleRepository.save(role);
                }
            }

            // Create admin user if it doesn't exist
            if (!userRepository.existsByUsername("admin")) {
                User admin = new User(
                        "admin",
                        "admin@capvest.com",
                        passwordEncoder.encode("admin123"),
                        "System Administrator"
                );

                Set<Role> roles = new HashSet<>();
                Role adminRole = roleRepository.findByName(ERole.ROLE_SYS_ADMIN)
                        .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                roles.add(adminRole);
                admin.setRoles(roles);
                userRepository.save(admin);
            }
        };
    }
}
