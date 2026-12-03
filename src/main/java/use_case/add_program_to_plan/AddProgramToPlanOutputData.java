package use_case.add_program_to_plan;

import java.util.List;
import java.util.Objects;

public final class AddProgramToPlanOutputData {
    private final List<String> programNames;
    private final String message;

    public AddProgramToPlanOutputData(List<String> programNames, String message) {
        this.programNames = List.copyOf(Objects.requireNonNull(programNames, "programNames"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<String> getProgramNames() { return programNames; }
    public String getMessage() { return message; }
}
