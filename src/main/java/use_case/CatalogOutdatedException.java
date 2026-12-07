package use_case;

/**
 * A {@link CatalogLoadException} that signals a catalog file has a lower schema version than the app supports. To
 * recover, download a fresh copy.
 */
public final class CatalogOutdatedException extends CatalogLoadException {
    /** Creates an exception with {@code message}. */
    public CatalogOutdatedException(String message) {
        super(message);
    }

    /** Creates an exception with {@code message}, caused by {@code cause}. */
    public CatalogOutdatedException(String message, Throwable cause) {
        super(message, cause);
    }
}
