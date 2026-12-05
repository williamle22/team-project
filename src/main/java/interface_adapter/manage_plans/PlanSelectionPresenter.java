package interface_adapter.manage_plans;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import use_case.PlanSummary;
import use_case.create_plan.CreatePlanOutputBoundary;
import use_case.delete_plan.DeletePlanOutputBoundary;
import use_case.duplicate_plan.DuplicatePlanOutputBoundary;
import use_case.list_plans.ListPlansOutputBoundary;
import use_case.rename_plan.RenamePlanOutputBoundary;
import use_case.select_plan.SelectPlanOutputBoundary;

/** Converts plan use case results into selector state. */
public final class PlanSelectionPresenter implements CreatePlanOutputBoundary, ListPlansOutputBoundary,
                                                     SelectPlanOutputBoundary, DuplicatePlanOutputBoundary,
                                                     RenamePlanOutputBoundary, DeletePlanOutputBoundary {
    private final PlanSelectionViewModel viewModel;

    /** Creates a plan selection presenter. */
    public PlanSelectionPresenter(PlanSelectionViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void present(List<PlanSummary> plans, UUID selectedPlanId) {
        List<PlanOption> options =
                plans.stream().map(plan -> new PlanOption(plan.getId(), plan.getName())).collect(Collectors.toList());
        update(new PlanSelectionState(options, selectedPlanId, ""));
    }

    @Override
    public void prepareFailView(String message) {
        PlanSelectionState current = viewModel.getState();
        update(new PlanSelectionState(current.getPlans(), current.getSelectedPlanId(), message));
    }

    private void update(PlanSelectionState state) {
        viewModel.setState(state);
        viewModel.firePropertyChanged();
    }
}
