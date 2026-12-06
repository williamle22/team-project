package use_case.remove_program_from_plan;

import java.util.Objects;
import java.util.UUID;

/** Represents data used by this part of the application. */
public final class RemoveProgramFromPlanInputData {
    private final UUID planId;
    private final String programCode;

    /** Creates a remove program from plan input data. */
    public RemoveProgramFromPlanInputData(UUID planId, String programCode) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.programCode = Objects.requireNonNull(programCode, "programCode");
    }

    public UUID getPlanId() {
        return planId;
    }

    public String getProgramCode() {
        return programCode;
    }
}
