package use_case.create_plan;

import java.util.List;
import use_case.PlanSummary;

/** Presents the updated plan list after plan creation. */
public interface CreatePlanOutputBoundary {
    /** Represents data used by this part of the application. */
    void present(List<PlanSummary> plans, java.util.UUID selectedPlanId);

    /** Represents data used by this part of the application. */
    void prepareFailView(String message);
}
