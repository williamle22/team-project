package use_case.remove_term_from_plan;

import entity.plan.Plan;
import entity.term.AcademicTerm;
import entity.term.Season;
import java.util.Objects;
import java.util.Optional;
import use_case.PlanRepository;
import use_case.TermRow;

/** Removes an empty academic term from a plan and saves the result. */
public final class RemoveTermInteractor implements RemoveTermInputBoundary {
    private final PlanRepository plans;
    private final RemoveTermOutputBoundary presenter;

    /** Creates a remove term interactor. */
    public RemoveTermInteractor(PlanRepository plans, RemoveTermOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(RemoveTermInputData input) {
        Objects.requireNonNull(input, "input");
        Season season;
        try {
            season = Season.valueOf(input.getSeason());
        } catch (IllegalArgumentException e) {
            presenter.prepareFailView("Unknown season: " + input.getSeason() + ".");
            return;
        }
        Optional<Plan> storedPlan = plans.findPlan(input.getPlanId());
        if (storedPlan.isEmpty()) {
            presenter.prepareFailView("The academic plan couldn't be found.");
            return;
        }

        Plan plan = storedPlan.get();
        AcademicTerm term = new AcademicTerm(season, input.getYear());
        try {
            plan.removeTerm(term);
        } catch (IllegalArgumentException | IllegalStateException e) {
            presenter.prepareFailView(e.getMessage());
            return;
        }

        plans.save(plan);
        presenter.prepareSuccessView(
                new RemoveTermOutputData(TermRow.fromPlan(plan), "Removed " + term + " from your plan."));
    }
}
