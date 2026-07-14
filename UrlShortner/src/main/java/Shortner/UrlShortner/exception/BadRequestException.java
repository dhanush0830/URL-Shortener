package Shortner.UrlShortner.exception;

/**
 * Exception thrown when user input or request payload is invalid or malformed.
 * Typically maps to an HTTP 400 Bad Request response.
 */
public class BadRequestException extends BaseException {
    public BadRequestException(String message) {
        super(message);
    }
}
