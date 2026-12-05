package use_case.rename_plan;

import java.util.List;
import java.util.UUID;
import use_case.PlanSummary;

/** Presents the plan list after a rename. */
public interface RenamePlanOutputBoundary {
    void present(List<PlanSummary> plans, UUID selectedPlanId);
    void prepareFailView(String message);
}
