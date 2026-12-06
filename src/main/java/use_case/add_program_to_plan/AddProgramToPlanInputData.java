package use_case.add_program_to_plan;

import java.util.Objects;
import java.util.UUID;

/** Represents data used by this part of the application. */
public final class AddProgramToPlanInputData {
    private final UUID planId;
    private final String programCode;

    /** Creates a add program to plan input data. */
    public AddProgramToPlanInputData(UUID planId, String programCode) {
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
