package Shortner.UrlShortner.dto;

import java.time.Instant;

/**
 * A standard wrapper for all API responses, providing a consistent structure.
 * Using a generic Java record for immutability, thread-safety, and boilerplate-free definition.
 *
 * @param <T> the type of the payload data
 */
public record ApiResponse<T>(
    boolean success,
    String message,
    T data,
    Instant timestamp
) {
    public static <T> ApiResponse<T> success(T data, String message) {
        return new ApiResponse<>(true, message, data, Instant.now());
    }

    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Operation completed successfully");
    }

    public static <T> ApiResponse<T> success(String message) {
        return success(null, message);
    }
}
