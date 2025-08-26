package com.capvest.controller;

import com.capvest.dto.auth.JwtResponse;
import com.capvest.dto.auth.LoginRequest;
import com.capvest.dto.auth.TokenRefreshRequest;
import com.capvest.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * Authenticate a user and return JWT tokens
     */
    @PostMapping("/signin")
    public ResponseEntity<JwtResponse> authenticateUser(
            @Valid @RequestBody LoginRequest loginRequest
    ) {
        log.info("Authentication request for user: {}", loginRequest.username());
        JwtResponse response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh an access token using a refresh token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<JwtResponse> refreshToken(
            @Valid @RequestBody TokenRefreshRequest request
    ) {
        log.info("Refresh token request received");
        JwtResponse response = authService.refreshToken(request.refreshToken());
        return ResponseEntity.ok(response);
    }

    /**
     * Logout a user by invalidating their refresh token
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestHeader(value = "Authorization") String authHeader
    ) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String refreshToken = authHeader.substring(7);
            authService.deleteRefreshToken(refreshToken);
            log.info("User logged out successfully");
        }
        return ResponseEntity.ok().build();
    }

    /**
     * Validate a JWT token
     */
    @GetMapping("/validate")
    public ResponseEntity<Boolean> validateToken(
            @RequestHeader(value = "Authorization") String authHeader
    ) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            // The JwtAuthenticationFilter will handle token validation
            return ResponseEntity.ok(true);
        }
        return ResponseEntity.ok(false);
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String fullName,
            @RequestParam(required = false) Set<String> roles) {
        
        authService.registerUser(username, email, password, fullName, roles != null ? roles : new HashSet<>());
        return ResponseEntity.ok("User registered successfully!");
    }
}
