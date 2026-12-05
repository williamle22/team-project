package use_case.add_program_to_plan;

import java.util.List;
import java.util.Objects;
import use_case.ProgramRow;

/** Represents data used by this part of the application. */
public final class AddProgramToPlanOutputData {
    private final List<ProgramRow> programs;
    private final String message;

    /** Creates a add program to plan output data. */
    public AddProgramToPlanOutputData(List<ProgramRow> programs, String message) {
        this.programs = List.copyOf(Objects.requireNonNull(programs, "programs"));
        this.message = Objects.requireNonNull(message, "message");
    }

    public List<ProgramRow> getPrograms() {
        return programs;
    }

    public String getMessage() {
        return message;
    }
}
