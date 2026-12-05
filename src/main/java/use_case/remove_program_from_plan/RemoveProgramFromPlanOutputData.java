package use_case.remove_program_from_plan;

import use_case.ProgramRow;

import java.util.List;
import java.util.Objects;

public final class RemoveProgramFromPlanOutputData {
    private final List<ProgramRow> programs;
    private final String message;

    public RemoveProgramFromPlanOutputData(List<ProgramRow> programs, String message) {
        this.programs = List.copyOf(Objects.requireNonNull(programs, "programs"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<ProgramRow> getPrograms() { return programs; }
    public String getMessage() { return message; }
}
