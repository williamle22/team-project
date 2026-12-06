package use_case.update_program_status;

import entity.catalog.Program;
import entity.plan.Plan;
import entity.plan.ProgramStatus;
import java.util.Objects;
import java.util.Optional;
import use_case.CatalogReader;
import use_case.PlanRepository;
import use_case.ProgramRow;

/** Changes an existing program selection's status and returns the refreshed program rows. */
public final class UpdateProgramStatusInteractor implements UpdateProgramStatusInputBoundary {
    private final PlanRepository plans;
    private final CatalogReader catalog;
    private final UpdateProgramStatusOutputBoundary presenter;

    /** Creates a update program status interactor. */
    public UpdateProgramStatusInteractor(
            PlanRepository plans, CatalogReader catalog, UpdateProgramStatusOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(UpdateProgramStatusInputData input) {
        ProgramStatus status;
        try {
            status = ProgramStatus.valueOf(input.getStatus());
        } catch (IllegalArgumentException e) {
            presenter.prepareProgramFailView("Unknown program status: " + input.getStatus() + ".");
            return;
        }
        Optional<Plan> storedPlan = plans.findPlan(input.getPlanId());
        if (storedPlan.isEmpty()) {
            presenter.prepareProgramFailView("The academic plan couldn't be found.");
            return;
        }
        Plan plan = storedPlan.get();
        try {
            plan.setProgramStatus(input.getProgramCode(), status);
        } catch (IllegalArgumentException e) {
            presenter.prepareProgramFailView(e.getMessage());
            return;
        }
        plans.save(plan);
        String name = catalog.findProgram(input.getProgramCode()).map(Program::getTitle).orElse(input.getProgramCode());
        presenter.prepareSuccessView(new UpdateProgramStatusOutputData(
                ProgramRow.fromPlan(plan, catalog), "Updated " + name + " to " + status.name().toLowerCase() + "."));
    }
}
