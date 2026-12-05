package use_case.rename_plan;

import entity.plan.Plan;
import java.util.Objects;
import use_case.PlanRepository;

/** Renames a saved plan and persists the update. */
public final class RenamePlanInteractor implements RenamePlanInputBoundary {
    private final PlanRepository plans;
    private final RenamePlanOutputBoundary presenter;

    /** Creates a rename plan interactor. */
    public RenamePlanInteractor(PlanRepository plans, RenamePlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(RenamePlanInputData input) {
        Objects.requireNonNull(input, "input");
        String name = input.getName().trim();
        if (name.isEmpty()) {
            presenter.prepareFailView("Enter a plan name.");
            return;
        }
        Plan plan = plans.findPlan(input.getPlanId()).orElse(null);
        if (plan == null) {
            presenter.prepareFailView("The academic plan couldn't be found.");
            return;
        }
        plan.rename(name);
        plans.save(plan);
        presenter.present(plans.listPlans(), plan.getId());
    }
}
