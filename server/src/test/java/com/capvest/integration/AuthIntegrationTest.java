package com.capvest.integration;

import com.capvest.dto.auth.JwtResponse;
import com.capvest.dto.auth.LoginRequest;
import com.capvest.dto.auth.SignupRequest;
import com.capvest.dto.auth.TokenRefreshRequest;
import com.capvest.entity.Role;
import com.capvest.enums.ERole;
import com.capvest.repository.RoleRepository;
import com.capvest.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder encoder;

    @BeforeEach
    void setUp() {
        // Clear existing test data
        userRepository.deleteAll();
        roleRepository.deleteAll();

        // Setup test roles
        Role adminRole = new Role(ERole.ROLE_SYS_ADMIN);
        adminRole.setDescription("Admin Role");
        roleRepository.save(adminRole);

        // Setup test user
        com.capvest.entity.User user = new com.capvest.entity.User(
                "testadmin",
                "admin@test.com",
                encoder.encode("password123"),
                "Test Admin"
        );
        user.setRoles(Set.of(adminRole));
        userRepository.save(user);
    }

    @Test
    void whenValidLogin_thenReturnJwtToken() {
        // Given
        String loginUrl = "http://localhost:" + port + "/api/auth/signin";
        LoginRequest loginRequest = new LoginRequest("testadmin", "password123");
        HttpEntity<LoginRequest> request = new HttpEntity<>(loginRequest);

        // When
        ResponseEntity<JwtResponse> response = restTemplate.postForEntity(
                loginUrl, request, JwtResponse.class);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertNotNull(response.getBody().token());
        assertEquals("testadmin", response.getBody().username());
        assertTrue(response.getBody().roles().contains("ROLE_SYS_ADMIN"));
        assertNotNull(response.getBody().refreshToken());
    }

    @Test
    void whenInvalidLogin_thenReturnUnauthorized() {
        // Given
        String loginUrl = "http://localhost:" + port + "/api/auth/signin";
        LoginRequest loginRequest = new LoginRequest("testadmin", "wrongpassword");
        HttpEntity<LoginRequest> request = new HttpEntity<>(loginRequest);

        // When
        ResponseEntity<?> response = restTemplate.postForEntity(
                loginUrl, request, String.class);

        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
    
    @Test
    void whenRegisterNewUser_thenUserIsCreated() {
        // Given
        String registerUrl = "http://localhost:" + port + "/api/auth/signup";
        SignupRequest signupRequest = new SignupRequest(
            "newuser", 
            "newuser@test.com", 
            "password123",
            "New User"
        );
        
        // Add required roles
        Role userRole = new Role(ERole.ROLE_MAKER);
        userRole.setDescription("Maker Role");
        roleRepository.save(userRole);
        
        // When
        HttpEntity<SignupRequest> request = new HttpEntity<>(signupRequest);
        ResponseEntity<?> response = restTemplate.postForEntity(
                registerUrl, request, String.class);

        // Then
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(userRepository.existsByUsername("newuser"));
    }
    
    @Test
    void whenAccessProtectedEndpointWithoutToken_thenReturnUnauthorized() {
        // Given
        String testUrl = "http://localhost:" + port + "/api/test/user";
        
        // When
        ResponseEntity<String> response = restTemplate.getForEntity(
                testUrl, String.class);
                
        // Then
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    }
    
    @Test
    void whenAccessAdminEndpointWithUserRole_thenReturnForbidden() throws Exception {
        // Create a test user with USER role
        Role userRole = new Role(ERole.ROLE_MAKER);
        roleRepository.save(userRole);
        
        com.capvest.entity.User testUser = new com.capvest.entity.User(
            "testuser",
            "testuser@test.com",
            encoder.encode("password123"),
            "Test User"
        );
        testUser.setRoles(Set.of(userRole));
        userRepository.save(testUser);
        
        // Get JWT token
        String loginUrl = "http://localhost:" + port + "/api/auth/signin";
        LoginRequest loginRequest = new LoginRequest("testuser", "password123");
        HttpEntity<LoginRequest> loginRequestEntity = new HttpEntity<>(loginRequest);
        
        ResponseEntity<JwtResponse> loginResponse = restTemplate.postForEntity(
                loginUrl, loginRequestEntity, JwtResponse.class);
        String token = loginResponse.getBody().token();
        
        // Try to access admin endpoint
        String adminUrl = "http://localhost:" + port + "/api/test/admin";
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<?> request = new HttpEntity<>(headers);
        
        // When
        ResponseEntity<String> response = restTemplate.exchange(
                adminUrl, HttpMethod.GET, request, String.class);
                
        // Then
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }
    
    @Test
    void whenRefreshToken_thenReturnNewAccessToken() {
        // First login to get refresh token
        String loginUrl = "http://localhost:" + port + "/api/auth/signin";
        LoginRequest loginRequest = new LoginRequest("testadmin", "password123");
        HttpEntity<LoginRequest> loginRequestEntity = new HttpEntity<>(loginRequest);
        
        ResponseEntity<JwtResponse> loginResponse = restTemplate.postForEntity(
                loginUrl, loginRequestEntity, JwtResponse.class);
        String refreshToken = loginResponse.getBody().refreshToken();
        
        // When: Use refresh token to get new access token
        String refreshUrl = "http://localhost:" + port + "/api/auth/refreshtoken";
        TokenRefreshRequest refreshRequest = new TokenRefreshRequest(refreshToken);
        HttpEntity<TokenRefreshRequest> refreshRequestEntity = new HttpEntity<>(refreshRequest);
        
        ResponseEntity<JwtResponse> refreshResponse = restTemplate.postForEntity(
                refreshUrl, refreshRequestEntity, JwtResponse.class);
                
        // Then
        assertEquals(HttpStatus.OK, refreshResponse.getStatusCode());
        assertNotNull(refreshResponse.getBody());
        assertNotNull(refreshResponse.getBody().token());
    }
}
