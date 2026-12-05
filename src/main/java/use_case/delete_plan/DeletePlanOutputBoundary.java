package use_case.delete_plan;

import java.util.List;
import java.util.UUID;
import use_case.PlanSummary;

/** Presents the remaining plans after deletion. */
public interface DeletePlanOutputBoundary {
    void present(List<PlanSummary> plans, UUID selectedPlanId);
    void prepareFailView(String message);
}
