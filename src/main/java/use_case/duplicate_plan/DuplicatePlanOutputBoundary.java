package use_case.duplicate_plan;

import java.util.List;
import java.util.UUID;
import use_case.PlanSummary;

/** Presents the updated plan list after duplication. */
public interface DuplicatePlanOutputBoundary {
    /** Represents data used by this part of the application. */
    void present(List<PlanSummary> plans, UUID selectedPlanId);

    /** Represents data used by this part of the application. */
    void prepareFailView(String message);
}
