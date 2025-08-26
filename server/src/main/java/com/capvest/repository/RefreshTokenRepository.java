package com.capvest.repository;

import com.capvest.entity.RefreshToken;
import com.capvest.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    
    /**
     * Find a refresh token by its token value
     */
    Optional<RefreshToken> findByToken(String token);
    
    /**
     * Delete a refresh token by its token value
     */
    @Modifying
    int deleteByToken(String token);
    
    /**
     * Delete all refresh tokens for a specific user
     */
    @Modifying
    void deleteByUser(User user);
    
    /**
     * Find a refresh token by user
     */
    Optional<RefreshToken> findByUser(User user);
}
