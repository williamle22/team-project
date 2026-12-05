package use_case.update_program_status;

/** Defines the input boundary for this use case. */
public interface UpdateProgramStatusInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(UpdateProgramStatusInputData input);
}
