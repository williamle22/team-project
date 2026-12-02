package interface_adapter.dgx;

import entity.term.Season;
import use_case.remove_term_from_plan.RemoveTermInputData;
import use_case.remove_term_from_plan.RemoveTermInputBoundary;

import java.util.Objects;
import java.util.UUID;

/** Sends a request to remove a term from a plan. */
public final class RemoveTermController {
    private final RemoveTermInputBoundary interactor;

    public RemoveTermController(RemoveTermInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor, "interactor");
    }

    public void execute(UUID planId, Season season, int year) {
        interactor.execute(new RemoveTermInputData(planId, season, year));
    }
}
