package use_case.delete_plan;

/** Deletes a saved plan. */
public interface DeletePlanInputBoundary {
    /** Represents data used by this part of the application. */
    void execute(DeletePlanInputData input);
}
