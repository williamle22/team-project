package interface_adapter.dgx;

import java.util.Objects;
import entity.plan.ProgramStatus;

/** Display-ready program selection used by the academic planner. */
public final class PlannerProgram {
    private final String code;
    private final String name;
    private final ProgramStatus status;

    public PlannerProgram(String code, String name, ProgramStatus status) {
        this.code = Objects.requireNonNull(code, "code");
        this.name = Objects.requireNonNull(name, "name");
        this.status = Objects.requireNonNull(status, "status");
    }

    public String getCode() { return code; }
    public String getName() { return name; }
    public ProgramStatus getStatus() { return status; }
}
