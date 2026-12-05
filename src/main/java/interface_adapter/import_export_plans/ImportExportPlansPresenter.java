package interface_adapter.import_export_plans;

import java.util.Objects;
import use_case.import_export_plans.ImportExportPlansOutputBoundary;
import use_case.import_export_plans.ImportExportPlansOutputData;

public class ImportExportPlansPresenter implements ImportExportPlansOutputBoundary {
    private static final String DUPLICATE_ID_NOTE =
            " It had the same id as a saved plan, so it was added as a new plan.";

    private final ImportExportPlansViewModel viewModel;

    public ImportExportPlansPresenter(ImportExportPlansViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel");
    }

    @Override
    public void prepareSuccessView(ImportExportPlansOutputData outputData) {
        Objects.requireNonNull(outputData, "outputData");
        String action = outputData.getAction();

        if ("export".equalsIgnoreCase(action)) {
            String fileName = outputData.getFilePath().getFileName() != null
                    ? outputData.getFilePath().getFileName().toString()
                    : outputData.getFilePath().toString();
            String message = "Exported " + outputData.getPlanName() + " to " + fileName + ".";
            viewModel.setState(new ImportExportPlansState(message, null));
        } else {
            StringBuilder message = new StringBuilder("Imported ")
                    .append(outputData.getPlanName())
                    .append(".");
            if (outputData.isNewId()) {
                message.append(DUPLICATE_ID_NOTE);
            }
            viewModel.setState(new ImportExportPlansState(message.toString(), outputData.getPlanId()));
        }
    }

    @Override
    public void prepareFailView(String errorMessage) {
        viewModel.setState(new ImportExportPlansState(errorMessage != null ? errorMessage : "", null));
    }
}
