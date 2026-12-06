package use_case.remove_program_from_plan;

/** Defines the output boundary for this use case. */
public interface RemoveProgramFromPlanOutputBoundary {
    /** Represents data used by this part of the application. */
    void prepareSuccessView(RemoveProgramFromPlanOutputData data);

    /** Represents data used by this part of the application. */
    void prepareProgramFailView(String message);
}
