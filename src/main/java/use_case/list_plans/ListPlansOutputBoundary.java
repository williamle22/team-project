package use_case.list_plans;

import java.util.List;
import java.util.UUID;
import use_case.PlanSummary;

/** Presents available plans and the plan to select. */
public interface ListPlansOutputBoundary {
    /** Represents data used by this part of the application. */
    void present(List<PlanSummary> plans, UUID selectedPlanId);

    /** Represents data used by this part of the application. */
    void prepareFailView(String message);
}
