package use_case.import_export_plans;

import entity.plan.Plan;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import use_case.PlanFileGateway;
import use_case.PlanFormatException;
import use_case.PlanRepository;
import use_case.PlanStorageException;

public class ImportExportPlansInteractor implements ImportExportPlansInputBoundary {
    private final PlanRepository planRepository;
    private final PlanFileGateway planFileGateway;
    private final ImportExportPlansOutputBoundary presenter;

    public ImportExportPlansInteractor(PlanRepository planRepository,
                                       PlanFileGateway planFileGateway,
                                       ImportExportPlansOutputBoundary presenter) {
        this.planRepository = Objects.requireNonNull(planRepository, "planRepository");
        this.planFileGateway = Objects.requireNonNull(planFileGateway, "planFileGateway");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void executeExport(ImportExportPlansInputData inputData) {
        Objects.requireNonNull(inputData, "inputData");
        UUID planId = inputData.getPlanId();
        if (planId == null) {
            presenter.prepareFailView("No plan selected to export.");
            return;
        }

        Optional<Plan> planOpt = planRepository.findPlan(planId);
        if (planOpt.isEmpty()) {
            presenter.prepareFailView("Plan not found: " + planId);
            return;
        }

        Plan plan = planOpt.get();
        try {
            planFileGateway.writePlanFile(plan, inputData.getFilePath());
            presenter.prepareSuccessView(
                    new ImportExportPlansOutputData(plan.getId(), plan.getName(), inputData.getFilePath(), "export"));
        } catch (PlanStorageException e) {
            presenter.prepareFailView("Failed to export plan: " + e.getMessage());
        }
    }

    @Override
    public void executeImport(ImportExportPlansInputData inputData) {
        Objects.requireNonNull(inputData, "inputData");
        try {
            Plan importedPlan = planFileGateway.readPlanFile(inputData.getFilePath());
            boolean newId = planRepository.findPlan(importedPlan.getId()).isPresent();
            Plan planToSave = newId ? importedPlan.copyWithNewId() : importedPlan; // duplicate ids
            planRepository.save(planToSave);
            presenter.prepareSuccessView(new ImportExportPlansOutputData(
                    planToSave.getId(), planToSave.getName(), inputData.getFilePath(), "import", newId));
        } catch (PlanFormatException | PlanStorageException e) {
            presenter.prepareFailView("Failed to import plan: " + e.getMessage());
        }
    }
}
