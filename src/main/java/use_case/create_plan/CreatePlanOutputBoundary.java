package use_case.create_plan;

import java.util.List;
import use_case.PlanSummary;

/** Presents the updated plan list after plan creation. */
public interface CreatePlanOutputBoundary {
    void present(List<PlanSummary> plans, java.util.UUID selectedPlanId);
    void prepareFailView(String message);
}
