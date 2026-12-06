package use_case.import_export_plans;

public interface ImportExportPlansOutputBoundary {
    void prepareSuccessView(ImportExportPlansOutputData outputData);

    void prepareFailView(String errorMessage);
}
