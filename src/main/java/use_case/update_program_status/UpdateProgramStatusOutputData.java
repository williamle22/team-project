package use_case.update_program_status;

import java.util.List;
import java.util.Objects;
import use_case.ProgramRow;

/** Represents data used by this part of the application. */
public final class UpdateProgramStatusOutputData {
    private final List<ProgramRow> programs;
    private final String message;

    /** Creates a update program status output data. */
    public UpdateProgramStatusOutputData(List<ProgramRow> programs, String message) {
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
