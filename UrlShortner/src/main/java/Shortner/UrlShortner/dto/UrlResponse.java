package Shortner.UrlShortner.dto;

import java.time.Instant;

/**
 * Data Transfer Object representing the details of a shortened URL returned to clients.
 */
public record UrlResponse(
    Long id,
    String longUrl,
    String shortUrl,
    String shortCode,
    long clicks,
    Instant createdAt,
    Instant expirationDate,
    Instant lastAccessed
) {}
