package use_case.delete_plan;

import java.util.List;
import java.util.UUID;
import use_case.PlanSummary;

/** Presents the remaining plans after deletion. */
public interface DeletePlanOutputBoundary {
    /** Represents data used by this part of the application. */
    void present(List<PlanSummary> plans, UUID selectedPlanId);

    /** Represents data used by this part of the application. */
    void prepareFailView(String message);
}
