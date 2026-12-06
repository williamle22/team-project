package use_case.add_term_to_plan;

import entity.plan.Plan;
import entity.term.AcademicTerm;
import entity.term.Season;
import java.util.Objects;
import java.util.Optional;
import use_case.PlanRepository;
import use_case.TermRow;

/** Adds and saves the next academic term in a plan. */
public final class AddTermToPlanInteractor implements AddTermToPlanInputBoundary {
    private final PlanRepository plans;
    private final AddTermToPlanOutputBoundary presenter;

    /** Creates a add term to plan interactor. */
    public AddTermToPlanInteractor(PlanRepository plans, AddTermToPlanOutputBoundary presenter) {
        this.plans = Objects.requireNonNull(plans, "plans");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(AddTermToPlanInputData input) {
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
        if (plan.getTerms().contains(term)) {
            presenter.prepareFailView(term + " is already in your plan.");
            return;
        }
        plan.addTerm(term);

        plans.save(plan);
        presenter.prepareSuccessView(
                new AddTermToPlanOutputData(TermRow.fromPlan(plan), "Added " + term + " to your plan."));
    }
}
