package use_case.delete_plan;

import java.util.Objects;
import java.util.UUID;

/** Identity of the plan to delete. */
public final class DeletePlanInputData {
    private final UUID planId;

    /** Creates a delete plan input data. */
    public DeletePlanInputData(UUID planId) {
        this.planId = Objects.requireNonNull(planId, "planId");
    }

    public UUID getPlanId() {
        return planId;
    }
}
