package use_case.remove_program_from_plan;

import entity.catalog.Program;
import entity.plan.Plan;
import java.util.Objects;
import java.util.Optional;
import use_case.CatalogReader;
import use_case.PlanRepository;
import use_case.ProgramRow;

/** Removes a selected program from a plan and returns the remaining program rows. */
public final class RemoveProgramFromPlanInteractor implements RemoveProgramFromPlanInputBoundary {
    private final PlanRepository plans;
    private final CatalogReader catalog;
    private final RemoveProgramFromPlanOutputBoundary presenter;

    /** Creates a remove program from plan interactor. */
    public RemoveProgramFromPlanInteractor(
            PlanRepository plans, CatalogReader catalog, RemoveProgramFromPlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(RemoveProgramFromPlanInputData input) {
        Optional<Plan> storedPlan = plans.findPlan(input.getPlanId());
        if (storedPlan.isEmpty()) {
            presenter.prepareProgramFailView("The academic plan couldn't be found.");
            return;
        }
        Plan plan = storedPlan.get();
        Optional<Program> program = catalog.findProgram(input.getProgramCode());
        try {
            plan.removeProgram(input.getProgramCode());
        } catch (IllegalArgumentException e) {
            presenter.prepareProgramFailView(e.getMessage());
            return;
        }
        plans.save(plan);
        String name = program.map(Program::getTitle).orElse(input.getProgramCode());
        presenter.prepareSuccessView(new RemoveProgramFromPlanOutputData(
                ProgramRow.fromPlan(plan, catalog), "Removed " + name + " from the plan."));
    }
}
