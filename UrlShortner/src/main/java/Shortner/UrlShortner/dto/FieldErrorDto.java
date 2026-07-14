package Shortner.UrlShortner.dto;

/**
 * A data transfer object representing a validation error on a specific field of a request.
 * Utilizing Java records for immutability and conciseness.
 */
public record FieldErrorDto(
    String field,
    String message
) {}
