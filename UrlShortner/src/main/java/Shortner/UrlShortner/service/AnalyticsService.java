package Shortner.UrlShortner.service;

import Shortner.UrlShortner.entity.Analytics;
import Shortner.UrlShortner.entity.Url;
import Shortner.UrlShortner.repository.AnalyticsRepository;
import Shortner.UrlShortner.repository.UrlRepository;
import Shortner.UrlShortner.util.UserAgentParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Service managing URL analytics tracking.
 * Operations are executed asynchronously to isolate analytics processing
 * from user redirect request latencies.
 */
@Slf4j
@Service
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final UrlRepository urlRepository;

    public AnalyticsService(AnalyticsRepository analyticsRepository, UrlRepository urlRepository) {
        this.analyticsRepository = analyticsRepository;
        this.urlRepository = urlRepository;
    }

    /**
     * Captures redirection metadata asynchronously.
     * Managed under a dedicated thread executor 'analyticsTaskExecutor'.
     */
    @Async("analyticsTaskExecutor")
    @Transactional
    public void captureRedirectAnalytics(
            Long urlId,
            String userAgent,
            String clientIp,
            String referrer
    ) {
        log.info("Asynchronously capturing analytics for URL ID: {} on thread {}", urlId, Thread.currentThread().getName());
        
        Url url = urlRepository.findById(urlId).orElse(null);
        if (url == null) {
            log.warn("Could not capture analytics. URL with ID {} was deleted.", urlId);
            return;
        }

        // Increment click counts and record timestamp
        url.setClicks(url.getClicks() + 1);
        url.setLastAccessed(Instant.now());
        urlRepository.save(url);

        // Generate analytics details
        Analytics analytics = Analytics.builder()
                .url(url)
                .browser(UserAgentParser.getBrowser(userAgent))
                .os(UserAgentParser.getOperatingSystem(userAgent))
                .device(UserAgentParser.getDeviceType(userAgent))
                .ipAddress(clientIp)
                .referrer(referrer != null && !referrer.isBlank() ? referrer : "Direct")
                .build();

        analyticsRepository.save(analytics);
    }
}
