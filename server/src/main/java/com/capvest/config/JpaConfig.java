package com.capvest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Configuration class for JPA auditing and other JPA-related configurations
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaConfig {

    /**
     * Provides the current auditor (user) for JPA auditing
     * @return An AuditorAware implementation that provides the current user's ID
     */
    @Bean
    public AuditorAware<Long> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof org.springframework.security.core.userdetails.User)) {
                return Optional.empty();
            }
            
            // Assuming the user ID is stored in the UserDetails object's username
            org.springframework.security.core.userdetails.User user = 
                (org.springframework.security.core.userdetails.User) authentication.getPrincipal();
            try {
                return Optional.of(Long.parseLong(user.getUsername()));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        };
    }
}
