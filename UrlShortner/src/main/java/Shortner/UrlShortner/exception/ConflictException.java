package Shortner.UrlShortner.exception;

/**
 * Exception thrown when a resource conflict occurs, such as registering an already existing email
 * or attempting to create a custom URL alias that is already taken.
 * Typically maps to an HTTP 409 Conflict response.
 */
public class ConflictException extends BaseException {
    public ConflictException(String message) {
        super(message);
    }
}
