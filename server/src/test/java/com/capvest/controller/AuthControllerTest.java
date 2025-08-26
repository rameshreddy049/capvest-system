package com.capvest.controller;

import com.capvest.dto.auth.LoginRequest;
import com.capvest.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void authenticateUser_ValidCredentials_ReturnsJwtResponse() {
        // Arrange
        LoginRequest loginRequest = new LoginRequest("testuser", "password123");
        when(authService.authenticateUser(any(LoginRequest.class))).thenReturn(
                new JwtResponse("jwt-token", "Bearer", "testuser", "test@example.com", List.of("ROLE_USER"))
        );

        // Act
        ResponseEntity<?> response = authController.authenticateUser(loginRequest);

        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(authService, times(1)).authenticateUser(loginRequest);
    }

    @Test
    void registerUser_ValidInput_CreatesUser() {
        // Arrange
        doNothing().when(authService).registerUser("newuser", "new@example.com", "password123", "New User", new HashSet<>());

        // Act
        ResponseEntity<?> response = authController.registerUser("newuser", "new@example.com", "password123", "New User", null);

        // Assert
        assertNotNull(response);
        assertEquals(200, response.getStatusCodeValue());
        verify(authService, times(1)).registerUser("newuser", "new@example.com", "password123", "New User", new HashSet<>());
    }
}
