package use_case.add_program_to_plan;

import entity.catalog.Program;
import entity.plan.Plan;
import entity.plan.ProgramStatus;
import java.util.Objects;
import java.util.Optional;
import use_case.CatalogReader;
import use_case.PlanRepository;

/** Adds an intended program to a plan and returns the updated program rows. */
public final class AddProgramToPlanInteractor implements AddProgramToPlanInputBoundary {
    private final PlanRepository plans;
    private final CatalogReader catalog;
    private final AddProgramToPlanOutputBoundary presenter;

    /** Creates a add program to plan interactor. */
    public AddProgramToPlanInteractor(
            PlanRepository plans, CatalogReader catalog, AddProgramToPlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(AddProgramToPlanInputData input) {
        Optional<Plan> storedPlan = plans.findPlan(input.getPlanId());
        if (storedPlan.isEmpty()) {
            presenter.prepareProgramFailView("The academic plan couldn't be found.");
            return;
        }
        Optional<Program> selected = catalog.findProgram(input.getProgramCode());
        if (selected.isEmpty()) {
            presenter.prepareProgramFailView(
                    "Program " + input.getProgramCode() + " isn't available in the loaded catalog.");
            return;
        }

        Plan plan = storedPlan.get();
        try {
            plan.addProgram(selected.get().getCode(), ProgramStatus.INTENDED);
        } catch (IllegalArgumentException e) {
            presenter.prepareProgramFailView(e.getMessage());
            return;
        }
        plans.save(plan);
        presenter.prepareSuccessView(new AddProgramToPlanOutputData(use_case.ProgramRow.fromPlan(plan, catalog),
                "Added " + selected.get().getTitle() + " as an intended program."));
    }
}
