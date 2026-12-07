package interface_adapter.import_export_plans;

import java.util.UUID;

public class ImportExportPlansState {
    private final String message;
    private final UUID importedPlanId;

    public ImportExportPlansState() {
        this("", null);
    }

    public ImportExportPlansState(String message, UUID importedPlanId) {
        this.message = message != null ? message : "";
        this.importedPlanId = importedPlanId;
    }

    public String getMessage() {
        return message;
    }

    public UUID getImportedPlanId() {
        return importedPlanId;
    }
}
