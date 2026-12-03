package interface_adapter.dgx;

import java.util.Objects;

/** Display-ready program selection used by the academic planner. */
public final class PlannerProgram {
    private final String code;
    private final String name;

    public PlannerProgram(String code, String name) {
        this.code = Objects.requireNonNull(code, "code");
        this.name = Objects.requireNonNull(name, "name");
    }

    public String getCode() { return code; }
    public String getName() { return name; }
}
