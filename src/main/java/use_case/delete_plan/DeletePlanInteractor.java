package use_case.delete_plan;

import java.util.List;
import java.util.Objects;
import use_case.PlanRepository;
import use_case.PlanSummary;

/** Deletes a saved plan and selects the most recently saved remaining plan. */
public final class DeletePlanInteractor implements DeletePlanInputBoundary {
    private final PlanRepository plans;
    private final DeletePlanOutputBoundary presenter;

    /** Creates a delete plan interactor. */
    public DeletePlanInteractor(PlanRepository plans, DeletePlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(DeletePlanInputData input) {
        Objects.requireNonNull(input, "input");
        if (plans.findPlan(input.getPlanId()).isEmpty()) {
            presenter.prepareFailView("The academic plan couldn't be found.");
            return;
        }
        plans.delete(input.getPlanId());
        List<PlanSummary> remaining = plans.listPlans();
        presenter.present(remaining, remaining.isEmpty() ? null : remaining.get(0).getId());
    }
}
