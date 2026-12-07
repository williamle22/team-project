package use_case.duplicate_plan;

import java.util.Objects;
import java.util.UUID;

/** Source plan and name for a duplicated plan. */
public final class DuplicatePlanInputData {
    private final UUID sourcePlanId;
    private final String name;

    /** Creates a duplicate plan input data. */
    public DuplicatePlanInputData(UUID sourcePlanId, String name) {
        this.sourcePlanId = Objects.requireNonNull(sourcePlanId, "sourcePlanId");
        this.name = Objects.requireNonNull(name, "name");
    }

    public UUID getSourcePlanId() {
        return sourcePlanId;
    }

    public String getName() {
        return name;
    }
}
