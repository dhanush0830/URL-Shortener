package Shortner.UrlShortner.repository;

import Shortner.UrlShortner.entity.Analytics;
import Shortner.UrlShortner.entity.Url;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

/**
 * Spring Data JPA Repository for Analytics entities.
 * Handles database operations for redirect usage statistics.
 */
public interface AnalyticsRepository extends JpaRepository<Analytics, Long> {
    
    Page<Analytics> findByUrl(Url url, Pageable pageable);
    
    List<Analytics> findByUrl(Url url);

    @Modifying
    @Query("DELETE FROM Analytics a WHERE a.url.id = :urlId")
    void deleteByUrlId(@Param("urlId") Long urlId);

    @Query("SELECT a.browser, COUNT(a) FROM Analytics a GROUP BY a.browser")
    List<Object[]> getBrowserDistribution();

    @Query("SELECT a.os, COUNT(a) FROM Analytics a GROUP BY a.os")
    List<Object[]> getOsDistribution();

    @Query("SELECT a.device, COUNT(a) FROM Analytics a GROUP BY a.device")
    List<Object[]> getDeviceDistribution();
}
