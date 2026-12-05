package use_case.duplicate_plan;

/** Duplicates an existing plan. */
public interface DuplicatePlanInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(DuplicatePlanInputData input);
}
