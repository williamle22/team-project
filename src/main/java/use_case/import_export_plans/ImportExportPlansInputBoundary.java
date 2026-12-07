package use_case.import_export_plans;

public interface ImportExportPlansInputBoundary {
    void executeExport(ImportExportPlansInputData inputData);

    void executeImport(ImportExportPlansInputData inputData);
}