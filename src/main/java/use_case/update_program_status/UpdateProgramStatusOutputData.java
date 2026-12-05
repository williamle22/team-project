package use_case.update_program_status;

import use_case.ProgramRow;

import java.util.List;
import java.util.Objects;

public final class UpdateProgramStatusOutputData {
    private final List<ProgramRow> programs;
    private final String message;

    public UpdateProgramStatusOutputData(List<ProgramRow> programs, String message) {
        this.programs = List.copyOf(Objects.requireNonNull(programs, "programs"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<ProgramRow> getPrograms() { return programs; }
    public String getMessage() { return message; }
}
