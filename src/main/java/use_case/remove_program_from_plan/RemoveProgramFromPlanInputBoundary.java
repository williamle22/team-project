package use_case.remove_program_from_plan;

/** Defines the input boundary for this use case. */
public interface RemoveProgramFromPlanInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(RemoveProgramFromPlanInputData input);
}
