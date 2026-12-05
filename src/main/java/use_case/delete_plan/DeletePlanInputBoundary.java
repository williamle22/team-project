package use_case.delete_plan;

/** Deletes a saved plan. */
public interface DeletePlanInputBoundary {
    void execute(DeletePlanInputData input);
}
