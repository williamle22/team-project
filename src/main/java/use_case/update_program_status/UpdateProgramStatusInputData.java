package use_case.update_program_status;

import java.util.Objects;
import java.util.UUID;

/** Represents data used by this part of the application. */
public final class UpdateProgramStatusInputData {
    private final UUID planId;
    private final String programCode;
    private final String status;

    /** Creates a update program status input data. */
    public UpdateProgramStatusInputData(UUID planId, String programCode, String status) {
        this.planId = Objects.requireNonNull(planId, "planId");
        this.programCode = Objects.requireNonNull(programCode, "programCode");
        this.status = Objects.requireNonNull(status, "status");
    }

    public UUID getPlanId() {
        return planId;
    }

    public String getProgramCode() {
        return programCode;
    }

    public String getStatus() {
        return status;
    }
}
