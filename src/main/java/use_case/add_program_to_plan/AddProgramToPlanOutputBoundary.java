package use_case.add_program_to_plan;

/** Defines the output boundary for this use case. */
public interface AddProgramToPlanOutputBoundary {
    /** Represents data used by this part of the application. */
    void prepareSuccessView(AddProgramToPlanOutputData data);

    /** Represents data used by this part of the application. */
    void prepareProgramFailView(String message);
}
