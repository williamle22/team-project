package use_case.import_export_plans;

import java.nio.file.Path;
import java.util.Objects;
import java.util.UUID;

public final class ImportExportPlansOutputData {
    private final UUID planId;
    private final String planName;
    private final Path filePath;
    private final String action;
    private final boolean newId;

    public ImportExportPlansOutputData(UUID planId, String planName, Path filePath, String action) {
        this(planId, planName, filePath, action, false);
    }

    public ImportExportPlansOutputData(UUID planId,
                                       String planName,
                                       Path filePath,
                                       String action,
                                       boolean newId) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.planName = Objects.requireNonNull(planName, "planName");
        this.filePath = Objects.requireNonNull(filePath, "filePath");
        this.action = Objects.requireNonNull(action, "action");
        this.newId = newId;
    }

    public UUID getPlanId() {
        return planId;
    }

    public String getPlanName() {
        return planName;
    }

    public Path getFilePath() {
        return filePath;
    }

    public String getAction() {
        return action;
    }

    public boolean isNewId() {
        return newId;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ImportExportPlansOutputData)) {
            return false;
        }
        ImportExportPlansOutputData that = (ImportExportPlansOutputData) o;
        return newId == that.newId
                && Objects.equals(planId, that.planId)
                && Objects.equals(planName, that.planName)
                && Objects.equals(filePath, that.filePath)
                && Objects.equals(action, that.action);
    }

    @Override
    public int hashCode() {
        return Objects.hash(planId, planName, filePath, action, newId);
    }

    @Override
    public String toString() {
        return "ImportExportPlansOutputData{"
                + "planId=" + planId
                + ", planName='" + planName + '\''
                + ", filePath=" + filePath
                + ", action='" + action + '\''
                + ", newId=" + newId
                + '}';
    }
}
