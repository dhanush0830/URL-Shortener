package Shortner.UrlShortner.dto;

import java.util.Map;

/**
 * Data Transfer Object representing aggregated global metrics and client distributions
 * for platform-wide analytics monitoring.
 */
public record PlatformAnalyticsResponse(
    long totalUrls,
    long totalClicks,
    long totalUsers,
    Map<String, Long> browserDistribution,
    Map<String, Long> osDistribution,
    Map<String, Long> deviceDistribution
) {}
