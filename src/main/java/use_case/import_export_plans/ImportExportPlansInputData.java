package use_case.import_export_plans;

import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

public class ImportExportPlansInputData {
    private final UUID planId;
    private final Path filePath;

    public ImportExportPlansInputData(Path filePath) {
        this(null, filePath);
    }

    public ImportExportPlansInputData(UUID planId, Path filePath) {
        this.planId = planId;
        this.filePath = Objects.requireNonNull(filePath, "filePath");
    }

    public UUID getPlanId() {
        return planId;
    }

    public Path getFilePath() {
        return filePath;
    }
}
