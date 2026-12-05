package use_case;

/**
 * An unchecked exception that signals the app can't read a catalog file, for example because the file is missing
 * or a row is malformed.
 */
public class CatalogLoadException extends RuntimeException {
    /** Creates an exception with {@code message}. */
    public CatalogLoadException(String message) {
        super(message);
    }

    /** Creates an exception with {@code message}, caused by {@code cause}. */
    public CatalogLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
