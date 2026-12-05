package use_case.create_plan;

import entity.plan.Plan;
import java.util.Objects;
import use_case.PlanRepository;

/** Creates and saves an empty plan with its initial degree settings. */
public final class CreatePlanInteractor implements CreatePlanInputBoundary {
    private final PlanRepository plans;
    private final CreatePlanOutputBoundary presenter;

    /** Creates a create plan interactor. */
    public CreatePlanInteractor(PlanRepository plans, CreatePlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(CreatePlanInputData input) {
        Objects.requireNonNull(input, "input");
        String name = input.getName().trim();
        if (name.isEmpty()) {
            presenter.prepareFailView("Enter a plan name.");
            return;
        }
        Plan plan = Plan.create(name);
        plan.setDegree(input.getDegree());
        plans.save(plan);
        presenter.present(plans.listPlans(), plan.getId());
    }
}
