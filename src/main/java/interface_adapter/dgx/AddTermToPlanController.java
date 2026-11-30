package interface_adapter.dgx;

import use_case.add_term_to_plan.AddTermToPlanInputBoundary;
import use_case.add_term_to_plan.AddTermToPlanInputData;

import java.util.Objects;
import java.util.UUID;

/** Sends an add-term request for the bound plan. */
public final class AddTermToPlanController {
    private final AddTermToPlanInputBoundary interactor;

    public AddTermToPlanController(UUID planId, AddTermToPlanInputBoundary interactor) {
        this.interactor = Objects.requireNonNull(interactor, "interactor");
    }

    public void execute(UUID planId) {
        interactor.execute(new AddTermToPlanInputData(planId));
    }
}
