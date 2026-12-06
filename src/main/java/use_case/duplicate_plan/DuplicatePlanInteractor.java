package use_case.duplicate_plan;

import entity.plan.Plan;
import java.util.Objects;
import use_case.PlanRepository;

/** Copies a saved plan with a new id and user-supplied name. */
public final class DuplicatePlanInteractor implements DuplicatePlanInputBoundary {
    private final PlanRepository plans;
    private final DuplicatePlanOutputBoundary presenter;

    /** Creates a duplicate plan interactor. */
    public DuplicatePlanInteractor(PlanRepository plans, DuplicatePlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(DuplicatePlanInputData input) {
        Objects.requireNonNull(input, "input");
        String name = input.getName().trim();
        if (name.isEmpty()) {
            presenter.prepareFailView("Enter a name for the duplicate plan.");
            return;
        }
        Plan source = plans.findPlan(input.getSourcePlanId()).orElse(null);
        if (source == null) {
            presenter.prepareFailView("The plan to duplicate couldn't be found.");
            return;
        }
        Plan duplicate = source.copyWithNewId();
        duplicate.rename(name);
        plans.save(duplicate);
        presenter.present(plans.listPlans(), duplicate.getId());
    }
}
