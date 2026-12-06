package use_case.rename_plan;

import java.util.Objects;
import java.util.UUID;

/** New name and identity of the plan to rename. */
public final class RenamePlanInputData {
    private final UUID planId;
    private final String name;

    /** Creates a rename plan input data. */
    public RenamePlanInputData(UUID planId, String name) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.name = Objects.requireNonNull(name, "name");
    }

    public UUID getPlanId() {
        return planId;
    }

    public String getName() {
        return name;
    }
}
