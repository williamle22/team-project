package use_case.add_program_to_plan;

import entity.catalog.Program;
import entity.plan.Plan;
import entity.plan.ProgramSelection;
import entity.plan.ProgramStatus;
import use_case.CatalogReader;
import use_case.PlanRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/** Adds an intended program to a plan and returns the updated program names. */
public final class AddProgramToPlanInteractor implements AddProgramToPlanInputBoundary {
    private final PlanRepository plans;
    private final CatalogReader catalog;
    private final AddProgramToPlanOutputBoundary presenter;

    public AddProgramToPlanInteractor(PlanRepository plans, CatalogReader catalog,
                                     AddProgramToPlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.catalog = Objects.requireNonNull(catalog, "catalog");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(AddProgramToPlanInputData input) {
        Optional<Plan> storedPlan = plans.findPlan(input.getPlanId());
        if (storedPlan.isEmpty()) {
            presenter.prepareFailView("The academic plan couldn't be found.");
            return;
        }
        Optional<Program> selected = catalog.findProgram(input.getProgramCode());
        if (selected.isEmpty()) {
            presenter.prepareFailView("Program " + input.getProgramCode() + " isn't available in the loaded catalog.");
            return;
        }

        Plan plan = storedPlan.get();
        try {
            plan.addProgram(selected.get().getCode(), ProgramStatus.INTENDED);
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }
        plans.save(plan);
        List<String> names = plan.getPrograms().stream()
                .map(ProgramSelection::getCode)
                .map(catalog::findProgram)
                .flatMap(Optional::stream)
                .map(Program::getTitle)
                .collect(Collectors.toList());
        presenter.prepareSuccessView(new AddProgramToPlanOutputData(names,
                "Added " + selected.get().getTitle() + " as an intended program."));
    }
}
