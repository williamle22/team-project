package interface_adapter.import_export_plans;

import java.io.File;
import java.util.Objects;
import java.util.UUID;
import use_case.import_export_plans.ImportExportPlansInputBoundary;
import use_case.import_export_plans.ImportExportPlansInputData;

public class ImportExportPlansController {
    private final ImportExportPlansInputBoundary interactor;

    public ImportExportPlansController(ImportExportPlansInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor, "interactor");
    }

    public void exportPlan(UUID planId, File file) {
        Objects.requireNonNull(file, "file");
        interactor.executeExport(new ImportExportPlansInputData(planId, file.toPath()));
    }

    public void importPlan(File file) {
        Objects.requireNonNull(file, "file");
        interactor.executeImport(new ImportExportPlansInputData(null, file.toPath()));
    }
}
