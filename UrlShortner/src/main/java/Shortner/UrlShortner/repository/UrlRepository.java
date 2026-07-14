package Shortner.UrlShortner.repository;

import Shortner.UrlShortner.entity.Url;
import Shortner.UrlShortner.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

/**
 * Spring Data JPA Repository for Url entities.
 * Handles database operations for URL mappings and stats.
 */
public interface UrlRepository extends JpaRepository<Url, Long> {

    /**
     * Looks up short code during redirection. Must be extremely fast.
     */
    Optional<Url> findByShortCode(String shortCode);

    /**
     * Used to verify that generated or custom codes are unique.
     */
    boolean existsByShortCode(String shortCode);

    /**
     * Retrieves paginated URLs created by a specific user.
     */
    Page<Url> findByUser(User user, Pageable pageable);

    /**
     * Performs a paginated search across a user's URLs matching keyword patterns on long URL or short code.
     * Decoupled from method naming conventions using custom JPA Query (JPQL).
     */
    @Query("SELECT u FROM Url u WHERE u.user = :user AND " +
           "(LOWER(u.longUrl) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(u.shortCode) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Url> searchUrls(@Param("user") User user, @Param("keyword") String keyword, Pageable pageable);

    /**
     * Aggregates total click statistics across all shortened URLs.
     */
    @Query("SELECT COALESCE(SUM(u.clicks), 0) FROM Url u")
    long getTotalClicks();
}
