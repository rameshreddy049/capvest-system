package com.capvest.service;

import com.capvest.dto.auth.*;
import com.capvest.entity.RefreshToken;
import com.capvest.entity.Role;
import com.capvest.entity.User;
import com.capvest.enums.ERole;
import com.capvest.exception.TokenRefreshException;
import com.capvest.repository.RefreshTokenRepository;
import com.capvest.repository.RoleRepository;
import com.capvest.repository.UserRepository;
import com.capvest.security.JwtService;
import com.capvest.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
    private static final String ROLE_NOT_FOUND = "Error: Role is not found.";
    private static final String USERNAME_TAKEN = "Error: Username is already taken!";
    private static final String EMAIL_IN_USE = "Error: Email is already in use!";
    private static final String INVALID_CREDENTIALS = "Invalid username or password";
    
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    @Value("${app.jwt.refresh-token.expiration:2592000000}")
    private Long refreshTokenDurationMs;

    /**
     * Authenticates a user and returns JWT tokens
     */
    @Transactional
    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.username(),
                            loginRequest.password()
                    )
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
            
            // Generate access token
            String accessToken = jwtService.generateAccessToken(userDetails);
            
            // Generate refresh token
            RefreshToken refreshToken = createRefreshToken(userDetails.getId());
            
            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .collect(Collectors.toList());

            return new JwtResponse(
                    accessToken,
                    refreshToken.getToken(),
                    userDetails.getId(),
                    userDetails.getUsername(),
                    userDetails.getEmail(),
                    roles
            );
        } catch (BadCredentialsException e) {
            log.warn("Authentication failed for user: {}", loginRequest.username());
            throw new BadCredentialsException(INVALID_CREDENTIALS);
        }
    }
    
    /**
     * Refreshes the access token using a valid refresh token
     */
    @Transactional
    public JwtResponse refreshToken(String refreshToken) {
        return findRefreshToken(refreshToken)
                .map(this::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    UserDetailsImpl userDetails = UserDetailsImpl.build(user);
                    String newAccessToken = jwtService.generateAccessToken(userDetails);
                    
                    // Generate a new refresh token (optional: you can rotate refresh tokens)
                    RefreshToken newRefreshToken = refreshTokenRepository.save(
                            new RefreshToken(
                                    user,
                                    UUID.randomUUID().toString(),
                                    Instant.now().plusMillis(refreshTokenDurationMs)
                            )
                    );
                    
                    List<String> roles = user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .collect(Collectors.toList());
                    
                    return new JwtResponse(
                            newAccessToken,
                            newRefreshToken.getToken(),
                            user.getId(),
                            user.getUsername(),
                            user.getEmail(),
                            roles
                    );
                })
                .orElseThrow(() -> new TokenRefreshException(refreshToken, "Refresh token is not in database!"));
    }
    
    /**
     * Creates a new refresh token for the given user
     */
    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        RefreshToken refreshToken = new RefreshToken();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        // Delete existing refresh tokens for this user (optional: implement token rotation)
        refreshTokenRepository.deleteByUser(user);
        
        refreshToken.setUser(user);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        
        return refreshTokenRepository.save(refreshToken);
    }
    
    /**
     * Verifies if a refresh token has expired
     */
    private RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().compareTo(Instant.now()) < 0) {
            refreshTokenRepository.delete(token);
            throw new TokenRefreshException(token.getToken(), "Refresh token was expired. Please make a new signin request");
        }
        return token;
    }
    
    /**
     * Finds a refresh token by its value
     */
    private Optional<RefreshToken> findRefreshToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }
    
    /**
     * Deletes a refresh token (for logout functionality)
     */
    @Transactional
    public void deleteRefreshToken(String token) {
        refreshTokenRepository.deleteByToken(token);
    }
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.username(), loginRequest.password()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtService.generateToken((UserDetailsImpl) authentication.getPrincipal());
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();        
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return new JwtResponse(
                jwt,
                userDetails.getUsername(),
                userDetails.getEmail(),
                roles);
    }

    public void registerUser(String username, String email, String password, String fullName, Set<String> strRoles) {
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Error: Username is already taken!");
        }

        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Error: Email is already in use!");
        }

        // Create new user's account
        User user = new User(
                username,
                email,
                encoder.encode(password),
                fullName);

        Set<Role> roles = new HashSet<>();

        if (strRoles == null) {
            Role userRole = roleRepository.findByName(ERole.ROLE_VIEWER)
                    .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
            roles.add(userRole);
        } else {
            strRoles.forEach(role -> {
                switch (role) {
                    case "admin" -> {
                        Role adminRole = roleRepository.findByName(ERole.ROLE_SYS_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(adminRole);
                    }
                    case "maker" -> {
                        Role modRole = roleRepository.findByName(ERole.ROLE_MAKER)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(modRole);
                    }
                    case "checker" -> {
                        Role checkerRole = roleRepository.findByName(ERole.ROLE_CHECKER)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(checkerRole);
                    }
                    default -> {
                        Role userRole = roleRepository.findByName(ERole.ROLE_VIEWER)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(userRole);
                    }
                }
            });
        }

        user.setRoles(roles);
        userRepository.save(user);
    }
}
