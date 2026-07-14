package Shortner.UrlShortner.dto;

import java.util.List;

/**
 * Data Transfer Object containing access/refresh tokens and basic user metadata
 * returned to clients upon successful authentication or token refresh.
 */
public record TokenResponse(
    String accessToken,
    String refreshToken,
    String email,
    List<String> roles
) {}
