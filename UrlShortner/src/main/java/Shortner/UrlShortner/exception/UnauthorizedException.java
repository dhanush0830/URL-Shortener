package Shortner.UrlShortner.exception;

/**
 * Exception thrown when authentication credentials are missing, invalid, or expired.
 * Typically maps to an HTTP 401 Unauthorized response.
 */
public class UnauthorizedException extends BaseException {
    public UnauthorizedException(String message) {
        super(message);
    }
}
