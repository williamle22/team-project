package use_case.sync_catalog;

import use_case.CatalogReader;

/** The catalog that every use case reads. UC1 replaces it when a catalog loads. */
public interface LiveCatalog {
    /** Makes {@code catalog} the live catalog that every use case reads. */
    void replace(CatalogReader catalog);
}
