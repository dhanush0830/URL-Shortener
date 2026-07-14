package Shortner.UrlShortner.repository;

import Shortner.UrlShortner.entity.RefreshToken;
import Shortner.UrlShortner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import java.util.Optional;

/**
 * Spring Data JPA Repository for RefreshToken entities.
 * Handles database operations for authentication token refreshing.
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    
    Optional<RefreshToken> findByToken(String token);
    
    @Modifying
    int deleteByUser(User user);
}
