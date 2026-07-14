package Shortner.UrlShortner.dto;

import java.time.Instant;
import java.util.List;

/**
 * Data Transfer Object representing user account details exposed on the Admin Panel.
 */
public record UserResponse(
    Long id,
    String email,
    boolean isBlocked,
    List<String> roles,
    Instant createdAt
) {}
