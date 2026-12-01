package interface_adapter.dgx;

import use_case.add_term_to_plan.AddTermToPlanInputBoundary;
import use_case.add_term_to_plan.AddTermToPlanInputData;

import java.util.Objects;
import java.util.UUID;
import entity.term.Season;

/** Sends an add-term request for the bound plan. */
public final class AddTermToPlanController {
    private final AddTermToPlanInputBoundary interactor;

    public AddTermToPlanController(AddTermToPlanInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor, "interactor");
    }

    public void execute(UUID planId, Season season, int year) {
        interactor.execute(new AddTermToPlanInputData(planId, season, year));
    }
}
