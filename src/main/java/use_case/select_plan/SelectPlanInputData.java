package use_case.select_plan;

import java.util.Objects;
import java.util.UUID;

/** Identifier of the plan selected in the planner. */
public final class SelectPlanInputData {
    private final UUID planId;

    /** Creates a select plan input data. */
    public SelectPlanInputData(UUID planId) {
        this.planId = Objects.requireNonNull(planId, "planId");
    }

    public UUID getPlanId() {
        return planId;
    }
}
