package Shortner.UrlShortner.exception;

/**
 * Base exception class for all custom runtime exceptions in the application.
 * Extends RuntimeException to support unchecked exceptions that do not pollute
 * method signatures with "throws" declarations.
 */
public abstract class BaseException extends RuntimeException {
    protected BaseException(String message) {
        super(message);
    }
}
