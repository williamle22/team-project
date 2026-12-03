package interface_adapter.dgx;

import java.util.List;
import java.util.Objects;

public final class ProgramSectionState {
    private final List<String> programNames;
    private final String message;

    public ProgramSectionState() { this(List.of(), ""); }

    public ProgramSectionState(List<String> programNames, String message) {
        this.programNames = List.copyOf(Objects.requireNonNull(programNames, "programNames"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<String> getProgramNames() { return programNames; }
    public String getMessage() { return message; }
}
