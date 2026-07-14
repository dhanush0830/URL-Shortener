package Shortner.UrlShortner.exception;

/**
 * Exception thrown when a requested resource (e.g., User, URL) is not found.
 * Typically maps to an HTTP 404 Not Found response.
 */
public class ResourceNotFoundException extends BaseException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
