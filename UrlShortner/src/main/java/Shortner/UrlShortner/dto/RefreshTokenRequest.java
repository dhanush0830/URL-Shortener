package Shortner.UrlShortner.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object representing the payload sent to refresh an expired access token.
 */
public record RefreshTokenRequest(
    @NotBlank(message = "Refresh token must not be blank")
    String refreshToken
) {}
