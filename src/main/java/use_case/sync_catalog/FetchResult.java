package use_case.sync_catalog;

import java.util.Objects;
import java.util.Optional;

/**
 * The result of {@link CatalogSource#fetchIfNewer}: either the server's catalog hasn't changed, or the source
 * downloaded a new copy.
 */
public final class FetchResult {
    /**
     * The kind of result: {@code NOT_MODIFIED} if the server's catalog hasn't changed, or {@code DOWNLOADED} if the
     * source downloaded a new copy.
     */
    public enum Kind { NOT_MODIFIED, DOWNLOADED }

    private final Kind kind;
    private final DownloadedCatalog download;

    private FetchResult(Kind kind, DownloadedCatalog download) {
        this.kind = kind;
        this.download = download;
    }

    /** Returns a result that says the server's catalog hasn't changed. */
    public static FetchResult notModified() {
        return new FetchResult(Kind.NOT_MODIFIED, null);
    }

    /** Returns a result that holds {@code download}. */
    public static FetchResult downloaded(DownloadedCatalog download) {
        return new FetchResult(Kind.DOWNLOADED, Objects.requireNonNull(download, "download"));
    }

    public Kind getKind() {
        return kind;
    }

    /** Returns the download, or an empty {@code Optional} for {@link Kind#NOT_MODIFIED}. */
    public Optional<DownloadedCatalog> getDownload() {
        return Optional.ofNullable(download);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof FetchResult)) {
            return false;
        }
        FetchResult that = (FetchResult) o;
        return kind == that.kind && Objects.equals(download, that.download);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, download);
    }

    @Override
    public String toString() {
        return "FetchResult{" + kind + ", " + download + "}";
    }
}
