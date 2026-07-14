package Shortner.UrlShortner.repository;

import Shortner.UrlShortner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Spring Data JPA Repository for User entities.
 * Handles database operations for user accounts management.
 */
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    boolean existsByEmail(String email);
}
