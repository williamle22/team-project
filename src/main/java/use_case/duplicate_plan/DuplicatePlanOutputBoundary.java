package use_case.duplicate_plan;

import java.util.List;
import java.util.UUID;
import use_case.PlanSummary;

/** Presents the updated plan list after duplication. */
public interface DuplicatePlanOutputBoundary {
    void present(List<PlanSummary> plans, UUID selectedPlanId);
    void prepareFailView(String message);
}
