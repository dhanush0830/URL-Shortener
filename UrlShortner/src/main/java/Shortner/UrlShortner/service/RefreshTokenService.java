package Shortner.UrlShortner.service;

import Shortner.UrlShortner.entity.RefreshToken;
import Shortner.UrlShortner.entity.User;
import Shortner.UrlShortner.exception.ResourceNotFoundException;
import Shortner.UrlShortner.exception.UnauthorizedException;
import Shortner.UrlShortner.repository.RefreshTokenRepository;
import Shortner.UrlShortner.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

/**
 * Service managing user session Refresh Tokens.
 * Implements token rotation and cleanup to prevent database table bloat.
 */
@Service
public class RefreshTokenService {

    @Value("${app.jwt.refresh-expiration-ms}")
    private long refreshExpirationMs;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    /**
     * Constructor Injection only.
     */
    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, UserRepository userRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.userRepository = userRepository;
    }

    public Optional<RefreshToken> findByToken(String token) {
        return refreshTokenRepository.findByToken(token);
    }

    /**
     * Creates a new Refresh Token for a User.
     * Deletes any existing token for this user first (Token Rotation / Single active session cleanup).
     */
    @Transactional
    public RefreshToken createRefreshToken(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Enforce session hygiene: remove older tokens for this user and flush before inserting a new one
        // because GenerationType.IDENTITY executes the INSERT immediately before queued Hibernate DELETEs.
        refreshTokenRepository.deleteByUser(user);
        refreshTokenRepository.flush();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plusMillis(refreshExpirationMs))
                .build();

        return refreshTokenRepository.save(refreshToken);
    }

    /**
     * Verifies if a refresh token is expired.
     * Deletes expired tokens from the database and throws UnauthorizedException.
     */
    @Transactional
    public RefreshToken verifyExpiration(RefreshToken token) {
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new UnauthorizedException("Refresh token has expired. Please sign in again.");
        }
        return token;
    }

    /**
     * Deletes a refresh token associated with a User.
     */
    @Transactional
    public int deleteByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return refreshTokenRepository.deleteByUser(user);
    }
}
