package use_case.select_plan;

import java.util.Objects;
import use_case.PlanRepository;

/** Checks that the selected plan exists and returns it with the available plans. */
public final class SelectPlanInteractor implements SelectPlanInputBoundary {
    private final PlanRepository plans;
    private final SelectPlanOutputBoundary presenter;

    /** Creates a select plan interactor. */
    public SelectPlanInteractor(PlanRepository plans, SelectPlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(SelectPlanInputData input) {
        Objects.requireNonNull(input, "input");
        if (plans.findPlan(input.getPlanId()).isEmpty()) {
            presenter.prepareFailView("The academic plan couldn't be found.");
            return;
        }
        presenter.present(plans.listPlans(), input.getPlanId());
    }
}
