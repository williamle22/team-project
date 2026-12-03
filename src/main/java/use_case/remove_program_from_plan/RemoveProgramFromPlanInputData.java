package use_case.remove_program_from_plan;

import java.util.Objects;
import java.util.UUID;

public final class RemoveProgramFromPlanInputData {
    private final UUID planId;
    private final String programCode;

    public RemoveProgramFromPlanInputData(UUID planId, String programCode) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.programCode = Objects.requireNonNull(programCode, "programCode");
    }

    public UUID getPlanId() { return planId; }
    public String getProgramCode() { return programCode; }
}
