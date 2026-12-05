package use_case.select_plan;

import java.util.List;
import java.util.UUID;
import use_case.PlanSummary;

/** Presents the plan list with the selected plan. */
public interface SelectPlanOutputBoundary {
    void present(List<PlanSummary> plans, UUID selectedPlanId);
    void prepareFailView(String message);
}
