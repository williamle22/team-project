package use_case.update_program_status;

/** Defines the output boundary for this use case. */
public interface UpdateProgramStatusOutputBoundary {
    /** Represents data used by this part of the application. */
    void prepareSuccessView(UpdateProgramStatusOutputData data);

    /** Represents data used by this part of the application. */
    void prepareProgramFailView(String message);
}
