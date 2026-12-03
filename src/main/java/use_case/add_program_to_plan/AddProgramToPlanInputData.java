package use_case.add_program_to_plan;

import java.util.Objects;
import java.util.UUID;

public final class AddProgramToPlanInputData {
    private final UUID planId;
    private final String programCode;

    public AddProgramToPlanInputData(UUID planId, String programCode) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.programCode = Objects.requireNonNull(programCode, "programCode");
    }

    public UUID getPlanId() { return planId; }
    public String getProgramCode() { return programCode; }
}
