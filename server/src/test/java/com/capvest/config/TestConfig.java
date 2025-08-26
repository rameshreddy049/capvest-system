package com.capvest.config;

import com.capvest.entity.User;
import com.capvest.entity.form.FormConfig;
import com.capvest.entity.form.FormField;
import com.capvest.repository.UserRepository;
import com.capvest.repository.form.FormConfigRepository;
import com.capvest.repository.form.FormFieldRepository;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.Optional;

/**
 * Test configuration for setting up test data and beans
 */
@TestConfiguration
public class TestConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UserRepository userRepository) {
        return username -> {
            Optional<User> user = userRepository.findByUsername(username);
            if (user.isEmpty()) {
                throw new UsernameNotFoundException("User not found with username: " + username);
            }
            return user.get();
        };
    }

    @Bean
    public User testAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return userRepository.findByUsername("admin")
                .orElseGet(() -> {
                    User admin = new User();
                    admin.setUsername("admin");
                    admin.setPassword(passwordEncoder.encode("admin123"));
                    admin.setEmail("admin@example.com");
                    admin.setFirstName("Admin");
                    admin.setLastName("User");
                    admin.setActive(true);
                    return userRepository.save(admin);
                });
    }

    @Bean
    public FormConfig testFormConfig(FormConfigRepository formConfigRepository) {
        return formConfigRepository.findByCode("TEST_FORM")
                .orElseGet(() -> {
                    FormConfig formConfig = new FormConfig();
                    formConfig.setCode("TEST_FORM");
                    formConfig.setName("Test Form");
                    formConfig.setEntityType("com.example.Entity");
                    formConfig.setDescription("Test form configuration");
                    formConfig.setIsActive(true);
                    return formConfigRepository.save(formConfig);
                });
    }

    @Bean
    public FormField testFormField(FormConfigRepository formConfigRepository, FormFieldRepository formFieldRepository) {
        FormConfig formConfig = formConfigRepository.findByCode("TEST_FORM")
                .orElseThrow(() -> new IllegalStateException("Test form config not found"));

        return formFieldRepository.findByFormConfigAndFieldName(formConfig, "testField")
                .orElseGet(() -> {
                    FormField field = new FormField();
                    field.setFormConfig(formConfig);
                    field.setFieldName("testField");
                    field.setFieldLabel("Test Field");
                    field.setFieldType("text");
                    field.setDataType("string");
                    field.setIsRequired(true);
                    field.setDisplayOrder(1);
                    field.setIsActive(true);
                    return formFieldRepository.save(field);
                });
    }
}
