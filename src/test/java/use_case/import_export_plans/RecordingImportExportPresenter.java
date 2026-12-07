package use_case.import_export_plans;

import java.util.ArrayList;
import java.util.List;

final class RecordingImportExportPresenter implements ImportExportPlansOutputBoundary {
    private final List<ImportExportPlansOutputData> successViews = new ArrayList<>();
    private final List<String> failMessages = new ArrayList<>();

    @Override
    public void prepareSuccessView(ImportExportPlansOutputData outputData) {
        successViews.add(outputData);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        failMessages.add(errorMessage);
    }

    List<ImportExportPlansOutputData> getSuccessViews() {
        return successViews;
    }

    List<String> getFailMessages() {
        return failMessages;
    }

    ImportExportPlansOutputData lastSuccess() {
        return successViews.isEmpty() ? null : successViews.get(successViews.size() - 1);
    }

    String lastError() {
        return failMessages.isEmpty() ? null : failMessages.get(failMessages.size() - 1);
    }
}
