package Shortner.UrlShortner.dto;

import java.time.Instant;
import java.util.List;

/**
 * A standard wrapper for all API error responses, providing a consistent structure for error handling.
 * Using a Java record for immutability and concise definition.
 */
public record ApiErrorResponse(
    boolean success,
    String message,
    List<FieldErrorDto> errors,
    Instant timestamp
) {
    public static ApiErrorResponse of(String message, List<FieldErrorDto> errors) {
        return new ApiErrorResponse(false, message, errors, Instant.now());
    }

    public static ApiErrorResponse of(String message) {
        return of(message, null);
    }
}
