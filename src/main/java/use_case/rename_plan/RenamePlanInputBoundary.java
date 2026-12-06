package use_case.rename_plan;

/** Renames a saved plan. */
public interface RenamePlanInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(RenamePlanInputData input);
}
