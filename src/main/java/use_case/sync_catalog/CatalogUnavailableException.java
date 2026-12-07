package use_case.sync_catalog;

/**
 * A checked exception that signals the server couldn't provide the catalog, for example because the app is offline or
 * the server returned an error.
 */
public final class CatalogUnavailableException extends Exception {
    /** Creates an exception with {@code message}. */
    public CatalogUnavailableException(String message) {
        super(message);
    }

    /** Creates an exception with {@code message}, caused by {@code cause}. */
    public CatalogUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
