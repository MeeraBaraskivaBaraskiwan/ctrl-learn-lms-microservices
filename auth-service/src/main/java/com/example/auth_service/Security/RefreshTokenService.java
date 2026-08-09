package com.example.auth_service.Security;


import jakarta.transaction.Transactional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.auth_service.Exceptions.InvalidRefreshTokenException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class RefreshTokenService {

    private static final Logger logger = LoggerFactory.getLogger(RefreshTokenService.class);

      private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    public RefreshToken createRefreshToken(Long userId) {
        logger.info("Creating refresh token for user ID: {}", userId);


        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUserId(userId);
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setExpiryDate(Instant.now().plusSeconds(7 * 24 * 60 * 60)); // 7 days

        RefreshToken savedToken = refreshTokenRepository.save(refreshToken);
        logger.info("Refresh token created and saved: {}", savedToken.getToken());

        return savedToken;
    }

    public void debugAllTokens() {
        List<RefreshToken> tokens = refreshTokenRepository.findAll();
        logger.debug("Listing all refresh tokens in the database:");
        for (RefreshToken rt : tokens) {
            logger.debug("Token: {}, Expires: {}", rt.getToken(), rt.getExpiryDate());
        }
    }

    public RefreshToken verifyRefreshToken(String token) {
        logger.info("Verifying refresh token: {}", token);

        RefreshToken rt = refreshTokenRepository.findByToken(token)
                .filter(r -> r.getExpiryDate().isAfter(Instant.now()))
                .orElseThrow(() -> {
                    logger.warn("Token not found or expired: {}", token);
                    return new InvalidRefreshTokenException("Invalid or expired refresh token");
                });

        return rt;
    }

     @Transactional
    public RefreshToken rotateRefreshToken(RefreshToken oldToken) {
        Long userId = oldToken.getUserId();
        logger.info("Rotating refresh token for user ID: {}", userId);

        // Remove any existing tokens for this user
        refreshTokenRepository.deleteByUserId(userId);

        // Create and return a brand-new token
        RefreshToken newToken = createRefreshToken(userId);
        logger.info("New refresh token for user ID {}: {}", userId, newToken.getToken());
        return newToken;
    }

    @Transactional
    public void deleteByUserId(Long userId) {
        logger.info("Deleting refresh tokens for user ID: {}", userId);
        refreshTokenRepository.deleteByUserId(userId);
    }
}