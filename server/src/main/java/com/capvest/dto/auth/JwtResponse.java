package com.capvest.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record JwtResponse(
    @JsonProperty("access_token") String accessToken,
    @JsonProperty("token_type") String tokenType,
    @JsonProperty("refresh_token") String refreshToken,
    @JsonProperty("user_id") Long userId,
    String username,
    String email,
    List<String> roles
) {
    public JwtResponse(String accessToken, String refreshToken, Long userId, String username, String email, List<String> roles) {
        this(accessToken, "Bearer", refreshToken, userId, username, email, roles);
    }
}
