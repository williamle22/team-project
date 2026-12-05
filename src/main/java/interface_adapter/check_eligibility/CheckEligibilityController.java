package interface_adapter.check_eligibility;

import java.util.UUID;
import use_case.check_eligibility.CheckEligibilityInputBoundary;
import use_case.check_eligibility.CheckEligibilityInputData;

/** Starts Use Case 8. Call it after every change to a plan. The check runs on the calling thread. */
public final class CheckEligibilityController {
    private final CheckEligibilityInputBoundary interactor;

    /** Creates a controller. */
    public CheckEligibilityController(CheckEligibilityInputBoundary interactor) {
        this.interactor = interactor;
    }

    /** Checks each planned course in plan {@code planId}. */
    public void execute(UUID planId) {
        interactor.execute(new CheckEligibilityInputData(planId));
    }
}
