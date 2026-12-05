package use_case.duplicate_plan;

/** Duplicates an existing plan. */
public interface DuplicatePlanInputBoundary {
    void execute(DuplicatePlanInputData input);
}
