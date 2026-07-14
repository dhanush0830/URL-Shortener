package Shortner.UrlShortner.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/**
 * Data Transfer Object capturing parameters required to shorten a URL.
 */
public record UrlRequest(
    @NotBlank(message = "Long URL must not be blank")
    @Size(max = 2048, message = "Long URL length cannot exceed 2048 characters")
    @Pattern(regexp = "^(https?|ftp|file)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|]$", message = "Invalid long URL format")
    String longUrl,

    @Size(min = 3, max = 50, message = "Custom alias must be between 3 and 50 characters")
    @Pattern(regexp = "^[a-zA-Z0-9-_]*$", message = "Custom alias can only contain alphanumeric characters, hyphens, and underscores")
    String customAlias,

    @Future(message = "Expiration date must be in the future")
    Instant expirationDate
) {}
