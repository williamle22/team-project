package use_case.sync_catalog;

/**
 * Receives Use Case 1's results. The interactor calls {@link #prepareLoadingView()} first, then exactly one of the
 * other two methods.
 */
public interface SyncCatalogOutputBoundary {
    /**
     * Called at the start of each sync, before the interactor contacts the server. The view shows that course data is
     * loading.
     */
    void prepareLoadingView();

    /** Called with the catalog that the interactor loaded, after it becomes the live catalog. */
    void prepareSuccessView(SyncCatalogOutputData data);

    /** The interactor calls this when no catalog is available. Show {@code message} to the user. */
    void prepareFailView(String message);
}
